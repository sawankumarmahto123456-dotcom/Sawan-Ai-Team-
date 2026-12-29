package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SawanApp
import com.example.data.JsonCodec
import com.example.data.StudioSettings
import com.example.data.db.AiTaskEntity
import com.example.data.db.CalendarItemEntity
import com.example.data.db.CreatorProjectEntity
import com.example.data.db.MediaAssetEntity
import com.example.data.db.ThumbnailDesignEntity
import com.example.data.db.VideoEditProjectEntity
import com.example.model.AgentType
import com.example.model.AutomationMode
import com.example.model.ChecklistItem
import com.example.model.ContentLanguage
import com.example.model.DEFAULT_PUBLISH_CHECKLIST
import com.example.model.EditorTransition
import com.example.model.StudioSection
import com.example.model.SubtitleCue
import com.example.model.TaskStatus
import com.example.model.ThumbnailTextLayer
import com.example.model.VideoAspect
import com.example.model.VideoClipItem
import com.example.model.VideoEditorSnapshot
import com.example.util.ExportResult
import com.example.util.MediaUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ManagerRunState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val activeProjectId: Long? = null,
    val currentAgent: AgentType? = null,
    val message: String = ""
)

data class ThumbnailEditorState(
    val designName: String = "Bhojpuri DJ Thumbnail",
    val aspect: VideoAspect = VideoAspect.LANDSCAPE_16_9,
    val backgroundId: String = "neon_stage",
    val subjectPhotoUri: String = "",
    val subjectOffsetX: Float = 0.72f,
    val subjectOffsetY: Float = 0.56f,
    val subjectScale: Float = 1.0f,
    val layers: List<ThumbnailTextLayer> = listOf(
        ThumbnailTextLayer(
            id = "main_title",
            text = "सुपरहिट DJ\nधमाका!",
            xFraction = 0.34f,
            yFraction = 0.46f,
            scale = 1.15f,
            colorHex = 0xFFFFD166,
            strokeHex = 0xFF09090F,
            glowHex = 0xFFB366FF,
            enable3D = true,
            enableGlow = true
        ),
        ThumbnailTextLayer(
            id = "sub_title",
            text = "SAWAN EDITOR",
            xFraction = 0.34f,
            yFraction = 0.76f,
            scale = 0.58f,
            colorHex = 0xFFFFFFFF,
            strokeHex = 0xFF2F164A,
            glowHex = 0xFF38BDF8,
            enable3D = false,
            enableGlow = true
        )
    ),
    val selectedLayerId: String = "main_title",
    val isExporting: Boolean = false,
    val lastExport: ExportResult? = null
)

data class VideoEditorState(
    val projectTitle: String = "Untitled Edit",
    val clips: List<VideoClipItem> = emptyList(),
    val selectedClipId: String? = null,
    val aspect: VideoAspect = VideoAspect.PORTRAIT_9_16,
    val overlayText: String = "",
    val overlayColorHex: Long = 0xFFFFD166,
    val transition: EditorTransition = EditorTransition.FADE,
    val bgMusicUri: String? = null,
    val bgMusicName: String? = null,
    val bgMusicVolume: Float = 0.3f,
    val undoStack: List<VideoEditorSnapshot> = emptyList(),
    val redoStack: List<VideoEditorSnapshot> = emptyList(),
    val isExporting: Boolean = false,
    val exportProgress: Float = 0f,
    val lastExport: ExportResult? = null
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SawanApp
    private val repo = app.container.studioRepository
    private val settingsRepo = app.container.settingsRepository
    val aiRepo = app.container.aiRepository

    // Navigation
    private val _currentSection = MutableStateFlow(StudioSection.DASHBOARD)
    val currentSection: StateFlow<StudioSection> = _currentSection.asStateFlow()

    private val _sectionBackStack = MutableStateFlow<List<StudioSection>>(emptyList())

    // Global feedback banner / toast message
    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    // Reactive persistent state
    val settings: StateFlow<StudioSettings> = settingsRepo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioSettings())

    val projects: StateFlow<List<CreatorProjectEntity>> = repo.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<AiTaskEntity>> = repo.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedThumbnails: StateFlow<List<ThumbnailDesignEntity>> = repo.thumbnails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mediaAssets: StateFlow<List<MediaAssetEntity>> = repo.mediaAssets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val videoEditProjects: StateFlow<List<VideoEditProjectEntity>> = repo.videoEditProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarItems: StateFlow<List<CalendarItemEntity>> = repo.calendarItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Manager runtime state
    private val _managerState = MutableStateFlow(ManagerRunState())
    val managerState: StateFlow<ManagerRunState> = _managerState.asStateFlow()
    private var activeWorkflowJob: Job? = null

    // Standalone Agent Drafts
    private val _scriptOutput = MutableStateFlow("")
    val scriptOutput: StateFlow<String> = _scriptOutput.asStateFlow()
    private val _scriptBusy = MutableStateFlow(false)
    val scriptBusy: StateFlow<Boolean> = _scriptBusy.asStateFlow()

    private val _storyboardOutput = MutableStateFlow("")
    val storyboardOutput: StateFlow<String> = _storyboardOutput.asStateFlow()
    private val _storyboardBusy = MutableStateFlow(false)
    val storyboardBusy: StateFlow<Boolean> = _storyboardBusy.asStateFlow()

    private val _socialOutput = MutableStateFlow("")
    val socialOutput: StateFlow<String> = _socialOutput.asStateFlow()
    private val _socialBusy = MutableStateFlow(false)
    val socialBusy: StateFlow<Boolean> = _socialBusy.asStateFlow()

    private val _publishChecklist = MutableStateFlow(DEFAULT_PUBLISH_CHECKLIST)
    val publishChecklist: StateFlow<List<ChecklistItem>> = _publishChecklist.asStateFlow()

    // Voice & Captions state
    private val _subtitleCues = MutableStateFlow(
        listOf(
            SubtitleCue("cue_1", 0f, 3.5f, "नमस्कार दोस्तों, स्वागत है Sawan AI Studio में!"),
            SubtitleCue("cue_2", 3.5f, 7.5f, "आज हम एक शानदार वीडियो बनाना सीखेंगे।")
        )
    )
    val subtitleCues: StateFlow<List<SubtitleCue>> = _subtitleCues.asStateFlow()

    // Thumbnail & Video Editor live states
    private val _thumbState = MutableStateFlow(ThumbnailEditorState())
    val thumbState: StateFlow<ThumbnailEditorState> = _thumbState.asStateFlow()

    private val _editorState = MutableStateFlow(VideoEditorState())
    val editorState: StateFlow<VideoEditorState> = _editorState.asStateFlow()

    // Selected project for workspace viewing
    private val _selectedProjectId = MutableStateFlow<Long?>(null)
    val selectedProjectId: StateFlow<Long?> = _selectedProjectId.asStateFlow()

    fun navigateTo(section: StudioSection) {
        val current = _currentSection.value
        if (current == section) return
        if (section == StudioSection.DASHBOARD) {
            _sectionBackStack.value = emptyList()
        } else {
            _sectionBackStack.update { (it + current).takeLast(12) }
        }
        _currentSection.value = section
    }

    fun navigateBack(): Boolean {
        val stack = _sectionBackStack.value
        return if (stack.isNotEmpty()) {
            val prev = stack.last()
            _sectionBackStack.value = stack.dropLast(1)
            _currentSection.value = prev
            true
        } else if (_currentSection.value != StudioSection.DASHBOARD) {
            _currentSection.value = StudioSection.DASHBOARD
            true
        } else {
            false
        }
    }

    fun selectProject(id: Long?) {
        _selectedProjectId.value = id
    }

    fun consumeToast() {
        _statusToast.value = null
    }

    private fun showToast(msg: String) {
        _statusToast.value = msg
    }

    // ---- SETTINGS ----
    fun updateCreatorName(name: String) = viewModelScope.launch {
        settingsRepo.updateCreatorName(name)
        showToast("Creator profile updated")
    }

    fun updateDefaultLanguage(lang: ContentLanguage) = viewModelScope.launch {
        settingsRepo.updateDefaultLanguage(lang)
    }

    fun updateDefaultAspect(aspect: VideoAspect) = viewModelScope.launch {
        settingsRepo.updateDefaultAspect(aspect)
    }

    fun updateAutomationMode(mode: AutomationMode) = viewModelScope.launch {
        settingsRepo.updateAutomationMode(mode)
        showToast("Switched to ${mode.label}")
    }

    fun resetUsageCounters() = viewModelScope.launch {
        settingsRepo.resetUsageCounters()
        showToast("Daily credits restored to 500/500")
    }

    // ---- LOCAL EMAIL ACCOUNT ----
    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    fun clearAuthError() {
        _authError.value = null
    }

    fun registerWithEmail(
        displayName: String,
        rawEmail: String,
        password: String,
        confirmPassword: String
    ) {
        val email = rawEmail.trim().lowercase()
        val cleanName = displayName.trim().ifBlank { email.substringBefore("@") }
        when {
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _authError.value = "Please enter a valid email address."
                return
            }
            password.length < 8 -> {
                _authError.value = "Password must be at least 8 characters long."
                return
            }
            password != confirmPassword -> {
                _authError.value = "Passwords do not match."
                return
            }
        }
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            try {
                val existing = repo.getLocalUserByEmail(email)
                if (existing != null) {
                    _authError.value = "An account with this email already exists. Please sign in."
                    return@launch
                }
                val hashed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    com.example.util.PasswordHasher.hash(password.toCharArray())
                }
                repo.registerLocalUser(
                    com.example.data.db.LocalUserEntity(
                        email = email,
                        displayName = cleanName,
                        passwordHashBase64 = hashed.hashBase64,
                        passwordSaltBase64 = hashed.saltBase64
                    )
                )
                settingsRepo.setSignedInAccount(email, cleanName)
                showToast("Account created & signed in as $cleanName")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authError.value = "Could not create account. Please try again."
            } finally {
                _authBusy.value = false
            }
        }
    }

    fun signInWithEmail(rawEmail: String, password: String) {
        val email = rawEmail.trim().lowercase()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (password.isEmpty()) {
            _authError.value = "Please enter your password."
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            try {
                val user = repo.getLocalUserByEmail(email)
                val ok = if (user != null) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        com.example.util.PasswordHasher.verify(
                            password.toCharArray(),
                            user.passwordHashBase64,
                            user.passwordSaltBase64
                        )
                    }
                } else {
                    false
                }
                if (!ok || user == null) {
                    _authError.value = "Invalid email or password."
                    return@launch
                }
                settingsRepo.setSignedInAccount(user.email, user.displayName)
                showToast("Welcome back, ${user.displayName}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authError.value = "Sign-in failed. Please try again."
            } finally {
                _authBusy.value = false
            }
        }
    }

    fun signOutAccount() = viewModelScope.launch {
        settingsRepo.clearSignedInAccount()
        _authError.value = null
        showToast("Signed out")
    }

    private fun creditCostFor(agent: AgentType): Int = when (agent) {
        AgentType.SCRIPT_WRITER -> com.example.data.AiCreditCosts.SCRIPT_WRITER
        AgentType.VIDEO_CREATOR -> com.example.data.AiCreditCosts.VIDEO_CREATOR
        AgentType.THUMBNAIL_DESIGNER -> com.example.data.AiCreditCosts.THUMBNAIL_DESIGNER
        AgentType.VIDEO_EDITOR -> com.example.data.AiCreditCosts.VIDEO_EDITOR
        AgentType.SOCIAL_MEDIA -> com.example.data.AiCreditCosts.SOCIAL_MEDIA
        AgentType.VOICE_CAPTIONS -> com.example.data.AiCreditCosts.VOICE_CAPTIONS
    }

    private suspend fun tryConsumeCredits(cost: Int): Boolean {
        val ok = settingsRepo.consumeCredits(cost)
        if (!ok) {
            showToast("Daily 500 free credits used. Resets tomorrow — local editors remain free.")
        }
        return ok
    }

    // ---- AI MANAGER ORCHESTRATION ----
    fun startProjectWorkflow(
        topic: String,
        language: ContentLanguage,
        duration: String,
        aspect: VideoAspect,
        voiceoverPref: String,
        mode: AutomationMode,
        attachedMediaUris: List<String> = emptyList()
    ) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) {
            showToast("Please enter a video topic first")
            return
        }
        activeWorkflowJob?.cancel()
        activeWorkflowJob = viewModelScope.launch {
            try {
                val project = CreatorProjectEntity(
                    title = cleanTopic.take(48),
                    topic = cleanTopic,
                    language = language.name,
                    durationLabel = duration,
                    aspectRatio = aspect.name,
                    voiceoverPreference = voiceoverPref,
                    automationMode = mode.name,
                    status = TaskStatus.RUNNING.name,
                    attachedMediaUris = attachedMediaUris.joinToString(",")
                )
                val projectId = repo.saveProject(project)
                _selectedProjectId.value = projectId

                val workflowAgents = listOf(
                    AgentType.SCRIPT_WRITER,
                    AgentType.VIDEO_CREATOR,
                    AgentType.THUMBNAIL_DESIGNER,
                    AgentType.VIDEO_EDITOR,
                    AgentType.SOCIAL_MEDIA,
                    AgentType.VOICE_CAPTIONS
                )

                val createdTasks = workflowAgents.map { agent ->
                    val task = AiTaskEntity(
                        projectId = projectId,
                        agentType = agent.name,
                        title = "${agent.agentName}: ${cleanTopic.take(28)}",
                        inputPrompt = cleanTopic,
                        status = TaskStatus.PENDING.name,
                        progressPercent = 0,
                        isPlaceholder = true
                    )
                    val taskId = repo.saveTask(task)
                    task.copy(id = taskId)
                }

                _managerState.value = ManagerRunState(
                    isRunning = true,
                    isPaused = false,
                    activeProjectId = projectId,
                    message = "Delegating to ${workflowAgents.size} agents (${mode.label})..."
                )

                var updatedProject = project.copy(id = projectId)

                for (task in createdTasks) {
                    while (_managerState.value.isPaused) {
                        kotlinx.coroutines.delay(250)
                    }
                    val agent = AgentType.entries.first { it.name == task.agentType }
                    _managerState.update {
                        it.copy(currentAgent = agent, message = "Running ${agent.agentName}...")
                    }
                    repo.updateTask(task.copy(status = TaskStatus.RUNNING.name, progressPercent = 35))

                    if (!tryConsumeCredits(creditCostFor(agent))) {
                        repo.updateTask(task.copy(status = TaskStatus.CANCELLED.name))
                        _managerState.update {
                            it.copy(
                                isRunning = false,
                                isPaused = false,
                                message = "Paused — daily 500 free credits reached. Resets tomorrow."
                            )
                        }
                        return@launch
                    }

                    val result = aiRepo.runAgentTask(
                        agentType = agent,
                        topic = cleanTopic,
                        language = language,
                        duration = duration,
                        aspect = aspect,
                        voiceoverPref = voiceoverPref
                    )

                    val finalStatus = if (mode == AutomationMode.MANUAL_APPROVAL) {
                        TaskStatus.AWAITING_APPROVAL
                    } else {
                        TaskStatus.COMPLETED
                    }

                    repo.updateTask(
                        task.copy(
                            outputContent = result.content,
                            status = finalStatus.name,
                            progressPercent = 100,
                            isPlaceholder = result.isPlaceholder
                        )
                    )

                    updatedProject = when (agent) {
                        AgentType.SCRIPT_WRITER -> updatedProject.copy(scriptContent = result.content)
                        AgentType.VIDEO_CREATOR -> updatedProject.copy(storyboardContent = result.content)
                        AgentType.THUMBNAIL_DESIGNER -> updatedProject.copy(thumbnailPlan = result.content)
                        AgentType.VIDEO_EDITOR -> updatedProject.copy(editorPlan = result.content)
                        AgentType.SOCIAL_MEDIA -> updatedProject.copy(socialPackContent = result.content)
                        AgentType.VOICE_CAPTIONS -> updatedProject.copy(captionsContent = result.content)
                    }
                    repo.updateProject(updatedProject)

                    if (mode == AutomationMode.MANUAL_APPROVAL) {
                        _managerState.update {
                            it.copy(
                                isPaused = true,
                                message = "Waiting for your approval on ${agent.agentName}"
                            )
                        }
                    }
                }

                val projStatus = if (mode == AutomationMode.MANUAL_APPROVAL) {
                    TaskStatus.AWAITING_APPROVAL.name
                } else {
                    TaskStatus.COMPLETED.name
                }
                repo.updateProject(updatedProject.copy(status = projStatus))
                _managerState.value = ManagerRunState(
                    isRunning = false,
                    isPaused = false,
                    activeProjectId = projectId,
                    message = if (mode == AutomationMode.MANUAL_APPROVAL) {
                        "All drafts ready — review & approve each result."
                    } else {
                        "Project package assembled (Sample Mode)."
                    }
                )
                showToast("Project saved to My Projects")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _managerState.value = ManagerRunState(message = "Workflow error: ${e.localizedMessage}")
                showToast("Workflow failed: ${e.localizedMessage}")
            }
        }
    }

    fun pauseManager() {
        if (_managerState.value.isRunning) {
            _managerState.update { it.copy(isPaused = true, message = "Paused by user") }
            showToast("Tasks paused")
        }
    }

    fun resumeManager() {
        if (_managerState.value.isRunning && _managerState.value.isPaused) {
            _managerState.update { it.copy(isPaused = false, message = "Resuming workflow...") }
            showToast("Tasks resumed")
        }
    }

    fun cancelManager() {
        activeWorkflowJob?.cancel()
        activeWorkflowJob = null
        val pid = _managerState.value.activeProjectId
        _managerState.value = ManagerRunState(message = "Tasks cancelled by user")
        if (pid != null) {
            viewModelScope.launch {
                tasks.value.filter {
                    it.projectId == pid && (it.status == TaskStatus.PENDING.name || it.status == TaskStatus.RUNNING.name)
                }.forEach {
                    repo.updateTask(it.copy(status = TaskStatus.CANCELLED.name))
                }
            }
        }
        showToast("Workflow cancelled")
    }

    fun approveTask(task: AiTaskEntity) = viewModelScope.launch {
        repo.updateTask(task.copy(status = TaskStatus.APPROVED.name, progressPercent = 100))
        if (_managerState.value.isRunning && _managerState.value.isPaused) {
            _managerState.update { it.copy(isPaused = false, message = "Approved — continuing...") }
        }
        showToast("Result approved")
    }

    fun rejectTask(task: AiTaskEntity) = viewModelScope.launch {
        repo.updateTask(task.copy(status = TaskStatus.REJECTED.name))
        showToast("Result rejected — tap Regenerate to try again")
    }

    fun editTaskOutput(task: AiTaskEntity, newContent: String) = viewModelScope.launch {
        repo.updateTask(task.copy(outputContent = newContent, status = TaskStatus.APPROVED.name))
        syncTaskToProject(task.projectId, task.agentType, newContent)
        showToast("Edited result saved")
    }

    fun regenerateTask(task: AiTaskEntity) = viewModelScope.launch {
        val agent = AgentType.entries.firstOrNull { it.name == task.agentType } ?: return@launch
        val proj = projects.value.firstOrNull { it.id == task.projectId }
        val lang = ContentLanguage.entries.firstOrNull { it.name == proj?.language } ?: settings.value.defaultLanguage
        val aspect = VideoAspect.entries.firstOrNull { it.name == proj?.aspectRatio } ?: settings.value.defaultAspect
        val cost = creditCostFor(agent)
        if (!tryConsumeCredits(cost)) return@launch
        repo.updateTask(task.copy(status = TaskStatus.RUNNING.name, progressPercent = 40))
        val res = aiRepo.runAgentTask(
            agentType = agent,
            topic = task.inputPrompt,
            language = lang,
            duration = proj?.durationLabel ?: "60s",
            aspect = aspect,
            voiceoverPref = proj?.voiceoverPreference ?: "Emotional Hindi Voiceover"
        )
        repo.updateTask(
            task.copy(
                outputContent = res.content,
                status = TaskStatus.AWAITING_APPROVAL.name,
                progressPercent = 100,
                isPlaceholder = res.isPlaceholder
            )
        )
        syncTaskToProject(task.projectId, task.agentType, res.content)
        showToast("Regenerated sample output")
    }

    private suspend fun syncTaskToProject(projectId: Long, agentTypeName: String, content: String) {
        val proj = projects.value.firstOrNull { it.id == projectId } ?: return
        val agent = AgentType.entries.firstOrNull { it.name == agentTypeName } ?: return
        val updated = when (agent) {
            AgentType.SCRIPT_WRITER -> proj.copy(scriptContent = content)
            AgentType.VIDEO_CREATOR -> proj.copy(storyboardContent = content)
            AgentType.THUMBNAIL_DESIGNER -> proj.copy(thumbnailPlan = content)
            AgentType.VIDEO_EDITOR -> proj.copy(editorPlan = content)
            AgentType.SOCIAL_MEDIA -> proj.copy(socialPackContent = content)
            AgentType.VOICE_CAPTIONS -> proj.copy(captionsContent = content)
        }
        repo.updateProject(updated)
    }

    fun deleteProject(id: Long) = viewModelScope.launch {
        repo.deleteProject(id)
        if (_selectedProjectId.value == id) _selectedProjectId.value = null
        showToast("Project deleted")
    }

    // ---- STANDALONE AGENTS ----
    fun runScriptWriter(topic: String, language: ContentLanguage, duration: String, style: String) {
        viewModelScope.launch {
            if (!tryConsumeCredits(com.example.data.AiCreditCosts.SCRIPT_WRITER)) return@launch
            _scriptBusy.value = true
            val res = aiRepo.generateScript(topic, language, duration, style)
            _scriptOutput.value = res.content
            _scriptBusy.value = false
            repo.saveTask(
                AiTaskEntity(
                    agentType = AgentType.SCRIPT_WRITER.name,
                    title = "Script: ${topic.ifBlank { "Untitled" }.take(28)}",
                    inputPrompt = topic,
                    outputContent = res.content,
                    status = TaskStatus.COMPLETED.name,
                    progressPercent = 100,
                    isPlaceholder = res.isPlaceholder
                )
            )
        }
    }

    fun updateScriptOutput(text: String) {
        _scriptOutput.value = text
    }

    fun runVideoCreator(
        topic: String,
        language: ContentLanguage,
        duration: String,
        aspect: VideoAspect,
        voiceoverPref: String
    ) {
        viewModelScope.launch {
            if (!tryConsumeCredits(com.example.data.AiCreditCosts.VIDEO_CREATOR)) return@launch
            _storyboardBusy.value = true
            val res = aiRepo.generateVideoStoryboard(topic, language, duration, aspect, voiceoverPref)
            _storyboardOutput.value = res.content
            _storyboardBusy.value = false
            repo.saveTask(
                AiTaskEntity(
                    agentType = AgentType.VIDEO_CREATOR.name,
                    title = "Storyboard: ${topic.ifBlank { "Untitled" }.take(24)}",
                    inputPrompt = topic,
                    outputContent = res.content,
                    status = TaskStatus.COMPLETED.name,
                    progressPercent = 100,
                    isPlaceholder = res.isPlaceholder
                )
            )
        }
    }

    fun runSocialMedia(topic: String, language: ContentLanguage, aspect: VideoAspect) {
        viewModelScope.launch {
            if (!tryConsumeCredits(com.example.data.AiCreditCosts.SOCIAL_MEDIA)) return@launch
            _socialBusy.value = true
            val res = aiRepo.generateSocialPack(topic, language, aspect)
            _socialOutput.value = res.content
            _socialBusy.value = false
            repo.saveTask(
                AiTaskEntity(
                    agentType = AgentType.SOCIAL_MEDIA.name,
                    title = "Social Kit: ${topic.ifBlank { "Untitled" }.take(24)}",
                    inputPrompt = topic,
                    outputContent = res.content,
                    status = TaskStatus.COMPLETED.name,
                    progressPercent = 100,
                    isPlaceholder = res.isPlaceholder
                )
            )
        }
    }

    fun toggleChecklistItem(id: String) {
        _publishChecklist.update { list ->
            list.map { if (it.id == id) it.copy(done = !it.done) else it }
        }
    }

    fun addCalendarItem(title: String, platform: String, date: String, notes: String) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        repo.saveCalendarItem(
            CalendarItemEntity(
                title = title.trim(),
                platform = platform,
                scheduledDate = date.ifBlank { "This week" },
                status = "Planned",
                notes = notes.trim()
            )
        )
        showToast("Added to content calendar")
    }

    fun toggleCalendarStatus(item: CalendarItemEntity) = viewModelScope.launch {
        val next = if (item.status == "Ready") "Planned" else "Ready"
        repo.updateCalendarItem(item.copy(status = next))
    }

    fun deleteCalendarItem(id: Long) = viewModelScope.launch {
        repo.deleteCalendarItem(id)
    }

    // ---- VOICE & CAPTIONS ----
    fun addSubtitleCue(text: String, startSec: Float, endSec: Float) {
        if (text.isBlank()) return
        _subtitleCues.update {
            it + SubtitleCue(
                id = "cue_${System.currentTimeMillis()}",
                startSec = startSec.coerceAtLeast(0f),
                endSec = endSec.coerceAtLeast(startSec + 1f),
                text = text.trim()
            )
        }
    }

    fun updateSubtitleCue(id: String, newText: String) {
        _subtitleCues.update { list ->
            list.map { if (it.id == id) it.copy(text = newText) else it }
        }
    }

    fun deleteSubtitleCue(id: String) {
        _subtitleCues.update { list -> list.filterNot { it.id == id } }
    }

    fun generateSampleCaptions(topic: String, language: ContentLanguage) = viewModelScope.launch {
        if (!tryConsumeCredits(com.example.data.AiCreditCosts.VOICE_CAPTIONS)) return@launch
        val lines = when (language) {
            ContentLanguage.HINDI -> listOf(
                "रुकिए! $topic के बारे में सबसे बड़ी सीख!",
                "साफ़ कहानी और सही एडिटिंग ही असली जादू है।",
                "पसंद आया तो Like और Follow करें Sawan Editor को!"
            )
            ContentLanguage.BHOJPURI -> listOf(
                "रुक जा भाई! $topic पर ई वीडियो देखऽ!",
                "बढ़िया आवाज़ आ दमदार एडिटिंग से बनी सुपरहिट रील।",
                "नीक लागल त शेयर करीं आ Sawan Editor से जुड़ीं!"
            )
            ContentLanguage.ENGLISH -> listOf(
                "Stop scrolling — here is the truth about $topic.",
                "Sharp pacing and crisp captions keep viewers watching.",
                "Save this reel and follow Sawan Editor!"
            )
        }
        _subtitleCues.value = lines.mapIndexed { idx, line ->
            SubtitleCue("gen_${System.currentTimeMillis()}_$idx", idx * 4f, (idx + 1) * 4f, line)
        }
        showToast("Sample subtitles loaded — edit anytime")
    }

    // ---- THUMBNAIL STUDIO ----
    fun updateThumbState(transform: (ThumbnailEditorState) -> ThumbnailEditorState) {
        _thumbState.update(transform)
    }

    fun addThumbTextLayer(initialText: String = "नया टाइटल") {
        val id = "layer_${System.currentTimeMillis()}"
        _thumbState.update { state ->
            state.copy(
                layers = state.layers + ThumbnailTextLayer(
                    id = id,
                    text = initialText,
                    xFraction = 0.5f,
                    yFraction = 0.35f,
                    scale = 0.85f,
                    colorHex = 0xFFFFFFFF,
                    strokeHex = 0xFF09090F,
                    glowHex = 0xFFB366FF
                ),
                selectedLayerId = id
            )
        }
    }

    fun updateSelectedThumbLayer(transform: (ThumbnailTextLayer) -> ThumbnailTextLayer) {
        _thumbState.update { state ->
            state.copy(
                layers = state.layers.map {
                    if (it.id == state.selectedLayerId) transform(it) else it
                }
            )
        }
    }

    fun deleteSelectedThumbLayer() {
        _thumbState.update { state ->
            if (state.layers.size <= 1) return@update state
            val remaining = state.layers.filterNot { it.id == state.selectedLayerId }
            state.copy(layers = remaining, selectedLayerId = remaining.first().id)
        }
    }

    fun saveThumbnailDesign(asTemplate: Boolean) = viewModelScope.launch {
        val st = _thumbState.value
        repo.saveThumbnail(
            ThumbnailDesignEntity(
                name = st.designName.ifBlank { "Untitled Thumbnail" },
                aspectRatio = st.aspect.name,
                backgroundId = st.backgroundId,
                subjectPhotoUri = st.subjectPhotoUri,
                subjectOffsetX = st.subjectOffsetX,
                subjectOffsetY = st.subjectOffsetY,
                subjectScale = st.subjectScale,
                textLayersJson = JsonCodec.encodeTextLayers(st.layers),
                isTemplate = asTemplate
            )
        )
        showToast(if (asTemplate) "Saved as template" else "Thumbnail version saved")
    }

    fun loadThumbnailDesign(design: ThumbnailDesignEntity) {
        val aspect = VideoAspect.entries.firstOrNull { it.name == design.aspectRatio } ?: VideoAspect.LANDSCAPE_16_9
        val layers = JsonCodec.decodeTextLayers(design.textLayersJson)
        _thumbState.value = ThumbnailEditorState(
            designName = design.name,
            aspect = aspect,
            backgroundId = design.backgroundId,
            subjectPhotoUri = design.subjectPhotoUri,
            subjectOffsetX = design.subjectOffsetX,
            subjectOffsetY = design.subjectOffsetY,
            subjectScale = design.subjectScale,
            layers = layers.ifEmpty { _thumbState.value.layers },
            selectedLayerId = layers.firstOrNull()?.id ?: ""
        )
        showToast("Loaded \"${design.name}\"")
    }

    fun exportThumbnail(asJpg: Boolean) = viewModelScope.launch {
        val st = _thumbState.value
        _thumbState.update { it.copy(isExporting = true) }
        val res = MediaUtils.exportThumbnail(
            context = app,
            designName = st.designName,
            aspect = st.aspect,
            backgroundId = st.backgroundId,
            subjectPhotoUri = st.subjectPhotoUri,
            subjectOffsetX = st.subjectOffsetX,
            subjectOffsetY = st.subjectOffsetY,
            subjectScale = st.subjectScale,
            layers = st.layers,
            asJpg = asJpg
        )
        res.onSuccess { exp ->
            settingsRepo.incrementLocalExports()
            repo.saveMediaAsset(
                MediaAssetEntity(
                    uriString = exp.contentUri.toString(),
                    displayName = exp.label,
                    mimeType = if (asJpg) "image/jpeg" else "image/png",
                    sizeBytes = exp.sizeBytes,
                    mediaCategory = "EXPORT"
                )
            )
            _thumbState.update { it.copy(isExporting = false, lastExport = exp) }
            showToast("Exported ${if (asJpg) "JPG" else "PNG"} to Gallery (Pictures/SawanAIStudio)")
        }.onFailure { err ->
            _thumbState.update { it.copy(isExporting = false) }
            showToast("Export failed: ${err.localizedMessage}")
        }
    }

    // ---- MEDIA LIBRARY ----
    fun registerPickedMedia(uri: Uri, fallbackCategory: String) = viewModelScope.launch {
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val info = MediaUtils.queryMediaInfo(app, uri)
        val category = when {
            info.mimeType.startsWith("video/") -> "VIDEO"
            info.mimeType.startsWith("audio/") -> "AUDIO"
            info.mimeType.startsWith("image/") -> "IMAGE"
            else -> fallbackCategory
        }
        repo.saveMediaAsset(
            MediaAssetEntity(
                uriString = uri.toString(),
                displayName = info.displayName,
                mimeType = info.mimeType,
                sizeBytes = info.sizeBytes,
                durationMs = info.durationMs,
                mediaCategory = category
            )
        )
        showToast("Imported ${info.displayName}")
    }

    fun deleteMediaAsset(id: Long) = viewModelScope.launch {
        repo.deleteMediaAsset(id)
        showToast("Removed from library")
    }

    // ---- VIDEO EDITOR (WITH REAL UNDO/REDO + LOCAL MP4 TRIM EXPORT) ----
    private fun snapshotOf(st: VideoEditorState) = VideoEditorSnapshot(
        clips = st.clips,
        aspect = st.aspect,
        overlayText = st.overlayText,
        overlayColorHex = st.overlayColorHex,
        transition = st.transition,
        bgMusicUri = st.bgMusicUri,
        bgMusicName = st.bgMusicName,
        bgMusicVolume = st.bgMusicVolume
    )

    private fun pushUndoAndUpdate(transform: (VideoEditorState) -> VideoEditorState) {
        _editorState.update { st ->
            val snap = snapshotOf(st)
            transform(st).copy(
                undoStack = (st.undoStack + snap).takeLast(20),
                redoStack = emptyList()
            )
        }
    }

    fun undoVideoEdit() {
        _editorState.update { st ->
            val prev = st.undoStack.lastOrNull() ?: return@update st
            st.copy(
                clips = prev.clips,
                aspect = prev.aspect,
                overlayText = prev.overlayText,
                overlayColorHex = prev.overlayColorHex,
                transition = prev.transition,
                bgMusicUri = prev.bgMusicUri,
                bgMusicName = prev.bgMusicName,
                bgMusicVolume = prev.bgMusicVolume,
                selectedClipId = prev.clips.firstOrNull()?.id,
                undoStack = st.undoStack.dropLast(1),
                redoStack = (st.redoStack + snapshotOf(st)).takeLast(20)
            )
        }
    }

    fun redoVideoEdit() {
        _editorState.update { st ->
            val next = st.redoStack.lastOrNull() ?: return@update st
            st.copy(
                clips = next.clips,
                aspect = next.aspect,
                overlayText = next.overlayText,
                overlayColorHex = next.overlayColorHex,
                transition = next.transition,
                bgMusicUri = next.bgMusicUri,
                bgMusicName = next.bgMusicName,
                bgMusicVolume = next.bgMusicVolume,
                selectedClipId = next.clips.firstOrNull()?.id,
                undoStack = (st.undoStack + snapshotOf(st)).takeLast(20),
                redoStack = st.redoStack.dropLast(1)
            )
        }
    }

    fun addVideoClipFromUri(uri: Uri) = viewModelScope.launch {
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val info = MediaUtils.queryMediaInfo(app, uri)
        val dur = if (info.durationMs > 0L) info.durationMs else 10_000L
        val clip = VideoClipItem(
            id = "clip_${System.currentTimeMillis()}",
            uriString = uri.toString(),
            title = info.displayName,
            durationMs = dur,
            trimStartMs = 0L,
            trimEndMs = dur
        )
        pushUndoAndUpdate { st ->
            st.copy(clips = st.clips + clip, selectedClipId = clip.id)
        }
        repo.saveMediaAsset(
            MediaAssetEntity(
                uriString = uri.toString(),
                displayName = info.displayName,
                mimeType = info.mimeType,
                sizeBytes = info.sizeBytes,
                durationMs = dur,
                mediaCategory = "VIDEO"
            )
        )
        showToast("Clip added locally")
    }

    fun attachBgMusicFromUri(uri: Uri) = viewModelScope.launch {
        val info = MediaUtils.queryMediaInfo(app, uri)
        pushUndoAndUpdate { it.copy(bgMusicUri = uri.toString(), bgMusicName = info.displayName) }
        showToast("Background music attached: ${info.displayName}")
    }

    fun selectClip(id: String) = _editorState.update { it.copy(selectedClipId = id) }

    fun updateSelectedClip(transform: (VideoClipItem) -> VideoClipItem) {
        pushUndoAndUpdate { st ->
            val cid = st.selectedClipId ?: return@pushUndoAndUpdate st
            st.copy(clips = st.clips.map { if (it.id == cid) transform(it) else it })
        }
    }

    fun splitSelectedClip() {
        val st = _editorState.value
        val clip = st.clips.firstOrNull { it.id == st.selectedClipId } ?: return
        val span = clip.trimEndMs - clip.trimStartMs
        if (span < 1000L) {
            showToast("Clip must be at least 1s to split")
            return
        }
        val mid = clip.trimStartMs + span / 2L
        val part1 = clip.copy(trimEndMs = mid, title = "${clip.title} (A)")
        val part2 = clip.copy(id = "clip_${System.currentTimeMillis()}", trimStartMs = mid, title = "${clip.title} (B)")
        pushUndoAndUpdate { cur ->
            val idx = cur.clips.indexOfFirst { it.id == clip.id }
            val next = cur.clips.toMutableList()
            if (idx >= 0) {
                next[idx] = part1
                next.add(idx + 1, part2)
            }
            cur.copy(clips = next, selectedClipId = part2.id)
        }
        showToast("Clip split at ${MediaUtils.formatMs(mid)}")
    }

    fun deleteSelectedClip() {
        pushUndoAndUpdate { st ->
            val rem = st.clips.filterNot { it.id == st.selectedClipId }
            st.copy(clips = rem, selectedClipId = rem.firstOrNull()?.id)
        }
    }

    fun updateEditorSettings(transform: (VideoEditorState) -> VideoEditorState) {
        pushUndoAndUpdate(transform)
    }

    fun setEditorTitle(title: String) {
        _editorState.update { it.copy(projectTitle = title) }
    }

    fun saveVideoEditProject() = viewModelScope.launch {
        val st = _editorState.value
        repo.saveVideoEditProject(
            VideoEditProjectEntity(
                title = st.projectTitle.ifBlank { "Untitled Edit" },
                aspectRatio = st.aspect.name,
                clipsJson = JsonCodec.encodeClips(st.clips),
                overlayText = st.overlayText,
                overlayColorHex = st.overlayColorHex,
                transition = st.transition.name,
                bgMusicUri = st.bgMusicUri.orEmpty(),
                bgMusicName = st.bgMusicName.orEmpty(),
                bgMusicVolume = st.bgMusicVolume
            )
        )
        showToast("Editing project saved locally")
    }

    fun loadVideoEditProject(entity: VideoEditProjectEntity) {
        val clips = JsonCodec.decodeClips(entity.clipsJson)
        _editorState.value = VideoEditorState(
            projectTitle = entity.title,
            clips = clips,
            selectedClipId = clips.firstOrNull()?.id,
            aspect = VideoAspect.entries.firstOrNull { it.name == entity.aspectRatio } ?: VideoAspect.PORTRAIT_9_16,
            overlayText = entity.overlayText,
            overlayColorHex = entity.overlayColorHex,
            transition = JsonCodec.parseTransition(entity.transition),
            bgMusicUri = entity.bgMusicUri.ifBlank { null },
            bgMusicName = entity.bgMusicName.ifBlank { null },
            bgMusicVolume = entity.bgMusicVolume
        )
        showToast("Opened \"${entity.title}\"")
    }

    fun exportTrimmedClip() = viewModelScope.launch {
        val st = _editorState.value
        val clip = st.clips.firstOrNull { it.id == st.selectedClipId } ?: st.clips.firstOrNull()
        if (clip == null) {
            showToast("Add a video clip first")
            return@launch
        }
        _editorState.update { it.copy(isExporting = true, exportProgress = 0.05f) }
        val result = MediaUtils.trimLocalMp4(
            context = app,
            sourceUri = Uri.parse(clip.uriString),
            startMs = clip.trimStartMs,
            endMs = clip.trimEndMs,
            outputBaseName = st.projectTitle,
            onProgress = { pct ->
                _editorState.update { it.copy(exportProgress = pct) }
            }
        )
        result.onSuccess { exp ->
            settingsRepo.incrementLocalExports()
            repo.saveMediaAsset(
                MediaAssetEntity(
                    uriString = exp.contentUri.toString(),
                    displayName = exp.label,
                    mimeType = "video/mp4",
                    sizeBytes = exp.sizeBytes,
                    mediaCategory = "EXPORT"
                )
            )
            _editorState.update { it.copy(isExporting = false, exportProgress = 1f, lastExport = exp) }
            showToast("Exported trimmed MP4 locally to Movies/SawanAIStudio")
        }.onFailure { err ->
            _editorState.update { it.copy(isExporting = false, exportProgress = 0f) }
            showToast("MP4 export failed: ${err.localizedMessage ?: "Unsupported codec/container"}")
        }
    }
}
