package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.StudioSection
import com.example.ui.components.AccentBadge
import com.example.ui.screens.AiManagerScreen
import androidx.compose.material.icons.outlined.AccountCircle
import com.example.ui.screens.AiTeamScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmailAuthScreen
import com.example.ui.screens.HelpTutorialsScreen
import com.example.ui.screens.MediaLibraryScreen
import com.example.ui.screens.MyProjectsScreen
import com.example.ui.screens.ScriptWriterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialMediaStudioScreen
import com.example.ui.screens.ThumbnailStudioScreen
import com.example.ui.screens.VideoCreatorScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.screens.VoiceCaptionsScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PurpleDeepContainer
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private fun iconFor(section: StudioSection): ImageVector = when (section) {
    StudioSection.DASHBOARD -> Icons.Outlined.Dashboard
    StudioSection.AI_MANAGER -> Icons.Outlined.SmartToy
    StudioSection.AI_TEAM -> Icons.Outlined.Groups
    StudioSection.VIDEO_CREATOR -> Icons.Outlined.MovieCreation
    StudioSection.THUMBNAIL_STUDIO -> Icons.Outlined.Brush
    StudioSection.VIDEO_EDITOR -> Icons.Outlined.VideoSettings
    StudioSection.SCRIPT_WRITER -> Icons.Outlined.TextFields
    StudioSection.VOICE_CAPTIONS -> Icons.Outlined.ClosedCaption
    StudioSection.SOCIAL_MEDIA -> Icons.Outlined.Share
    StudioSection.MY_PROJECTS -> Icons.Outlined.FolderOpen
    StudioSection.MEDIA_LIBRARY -> Icons.Outlined.PermMedia
    StudioSection.SETTINGS -> Icons.Outlined.Settings
    StudioSection.ACCOUNT -> Icons.Outlined.AccountCircle
    StudioSection.HELP -> Icons.Outlined.HelpOutline
}

private val PRIMARY_NAV = listOf(
    StudioSection.DASHBOARD,
    StudioSection.AI_MANAGER,
    StudioSection.THUMBNAIL_STUDIO,
    StudioSection.VIDEO_EDITOR,
    StudioSection.MY_PROJECTS
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SawanStudioApp(viewModel: StudioViewModel) {
    val section by viewModel.currentSection.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val thumbnails by viewModel.savedThumbnails.collectAsStateWithLifecycle()
    val mediaAssets by viewModel.mediaAssets.collectAsStateWithLifecycle()
    val videoProjects by viewModel.videoEditProjects.collectAsStateWithLifecycle()
    val calendarItems by viewModel.calendarItems.collectAsStateWithLifecycle()
    val managerState by viewModel.managerState.collectAsStateWithLifecycle()
    val thumbState by viewModel.thumbState.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val scriptOutput by viewModel.scriptOutput.collectAsStateWithLifecycle()
    val scriptBusy by viewModel.scriptBusy.collectAsStateWithLifecycle()
    val storyboardOutput by viewModel.storyboardOutput.collectAsStateWithLifecycle()
    val storyboardBusy by viewModel.storyboardBusy.collectAsStateWithLifecycle()
    val socialOutput by viewModel.socialOutput.collectAsStateWithLifecycle()
    val socialBusy by viewModel.socialBusy.collectAsStateWithLifecycle()
    val checklist by viewModel.publishChecklist.collectAsStateWithLifecycle()
    val subtitleCues by viewModel.subtitleCues.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()
    val toastMsg by viewModel.statusToast.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            snackbarHostState.showSnackbar(toastMsg!!)
            viewModel.consumeToast()
        }
    }

    BackHandler(enabled = drawerState.isOpen || section != StudioSection.DASHBOARD) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.navigateBack()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MidnightNavy,
                drawerContentColor = TextPrimary,
                modifier = Modifier.widthIn(max = 300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp, horizontal = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_sawan_logo),
                            contentDescription = "Sawan AI Studio logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, RoyalGold, RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text("SAWAN AI STUDIO", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("BY SAWAN EDITOR", style = MaterialTheme.typography.labelSmall, color = BrightGold)
                        }
                    }
                    HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                    StudioSection.entries.forEach { dest ->
                        NavigationDrawerItem(
                            icon = { Icon(iconFor(dest), contentDescription = dest.title) },
                            label = { Text(dest.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            selected = section == dest,
                            onClick = {
                                viewModel.navigateTo(dest)
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = PurpleDeepContainer,
                                selectedIconColor = BrightGold,
                                selectedTextColor = TextPrimary,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("drawer_${dest.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_sawan_logo),
                                    contentDescription = "Sawan logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, RoyalGold, CircleShape)
                                )
                                Column {
                                    Text(
                                        section.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_menu_drawer_button")
                            ) {
                                Icon(Icons.Outlined.Menu, contentDescription = "Open all studio sections", tint = TextPrimary)
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.navigateTo(StudioSection.ACCOUNT) },
                                modifier = Modifier.testTag("topbar_account_button")
                            ) {
                                Icon(
                                    Icons.Outlined.AccountCircle,
                                    contentDescription = if (settings.isSignedIn) "Account (${settings.signedInEmail})" else "Email Sign In",
                                    tint = if (settings.isSignedIn) BrightGold else TextPrimary
                                )
                            }
                            AccentBadge(
                                text = "SAMPLE AI",
                                accent = BrightGold,
                                container = GoldContainer,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MidnightNavy.copy(alpha = 0.96f),
                            titleContentColor = TextPrimary
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MidnightNavy,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            PRIMARY_NAV.forEach { dest ->
                                val selected = section == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(dest) },
                                    icon = { Icon(iconFor(dest), contentDescription = dest.shortTitle) },
                                    label = { Text(dest.shortTitle, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrightGold,
                                        selectedTextColor = BrightGold,
                                        indicatorColor = PurpleDeepContainer,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MidnightNavy,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.height(8.dp))
                            PRIMARY_NAV.forEach { dest ->
                                NavigationRailItem(
                                    selected = section == dest,
                                    onClick = { viewModel.navigateTo(dest) },
                                    icon = { Icon(iconFor(dest), contentDescription = dest.shortTitle) },
                                    label = { Text(dest.shortTitle) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = BrightGold,
                                        selectedTextColor = BrightGold,
                                        indicatorColor = PurpleDeepContainer,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedContent(
                            targetState = section,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "studio_section",
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        ) { active ->
                            when (active) {
                                StudioSection.DASHBOARD -> DashboardScreen(
                                    settings = settings,
                                    projects = projects,
                                    tasks = tasks,
                                    mediaAssets = mediaAssets,
                                    onNavigate = viewModel::navigateTo,
                                    onOpenProject = { id ->
                                        viewModel.selectProject(id)
                                        viewModel.navigateTo(StudioSection.MY_PROJECTS)
                                    }
                                )
                                StudioSection.AI_MANAGER -> AiManagerScreen(
                                    defaultLanguage = settings.defaultLanguage,
                                    defaultAspect = settings.defaultAspect,
                                    automationMode = settings.automationMode,
                                    managerState = managerState,
                                    tasks = tasks,
                                    creditsRemaining = settings.creditsRemaining,
                                    dailyCreditLimit = settings.dailyCreditLimit,
                                    onChangeMode = viewModel::updateAutomationMode,
                                    onStartAll = viewModel::startProjectWorkflow,
                                    onPause = viewModel::pauseManager,
                                    onResume = viewModel::resumeManager,
                                    onCancel = viewModel::cancelManager,
                                    onApproveTask = viewModel::approveTask,
                                    onRejectTask = viewModel::rejectTask,
                                    onEditTask = viewModel::editTaskOutput,
                                    onRegenerateTask = viewModel::regenerateTask,
                                    onMediaAttached = { uri -> viewModel.registerPickedMedia(uri, "IMAGE") }
                                )
                                StudioSection.AI_TEAM -> AiTeamScreen(onOpenAgent = viewModel::navigateTo)
                                StudioSection.VIDEO_CREATOR -> VideoCreatorScreen(
                                    defaultLanguage = settings.defaultLanguage,
                                    defaultAspect = settings.defaultAspect,
                                    output = storyboardOutput,
                                    isBusy = storyboardBusy,
                                    onGenerate = viewModel::runVideoCreator
                                )
                                StudioSection.THUMBNAIL_STUDIO -> ThumbnailStudioScreen(
                                    state = thumbState,
                                    savedDesigns = thumbnails,
                                    onUpdateState = viewModel::updateThumbState,
                                    onAddLayer = { viewModel.addThumbTextLayer() },
                                    onUpdateSelectedLayer = viewModel::updateSelectedThumbLayer,
                                    onDeleteSelectedLayer = viewModel::deleteSelectedThumbLayer,
                                    onSaveDesign = viewModel::saveThumbnailDesign,
                                    onLoadDesign = viewModel::loadThumbnailDesign,
                                    onExport = viewModel::exportThumbnail
                                )
                                StudioSection.VIDEO_EDITOR -> VideoEditorScreen(
                                    state = editorState,
                                    savedProjects = videoProjects,
                                    onSetTitle = viewModel::setEditorTitle,
                                    onAddVideoUri = viewModel::addVideoClipFromUri,
                                    onAttachAudioUri = viewModel::attachBgMusicFromUri,
                                    onSelectClip = viewModel::selectClip,
                                    onUpdateSelectedClip = viewModel::updateSelectedClip,
                                    onSplitSelected = viewModel::splitSelectedClip,
                                    onDeleteSelected = viewModel::deleteSelectedClip,
                                    onUpdateSettings = viewModel::updateEditorSettings,
                                    onUndo = viewModel::undoVideoEdit,
                                    onRedo = viewModel::redoVideoEdit,
                                    onSaveProject = viewModel::saveVideoEditProject,
                                    onLoadProject = viewModel::loadVideoEditProject,
                                    onExportTrimmedMp4 = viewModel::exportTrimmedClip
                                )
                                StudioSection.SCRIPT_WRITER -> ScriptWriterScreen(
                                    defaultLanguage = settings.defaultLanguage,
                                    output = scriptOutput,
                                    isBusy = scriptBusy,
                                    onGenerate = viewModel::runScriptWriter,
                                    onEditOutput = viewModel::updateScriptOutput
                                )
                                StudioSection.VOICE_CAPTIONS -> VoiceCaptionsScreen(
                                    defaultLanguage = settings.defaultLanguage,
                                    cues = subtitleCues,
                                    onAddCue = viewModel::addSubtitleCue,
                                    onUpdateCue = viewModel::updateSubtitleCue,
                                    onDeleteCue = viewModel::deleteSubtitleCue,
                                    onGenerateSampleCaptions = viewModel::generateSampleCaptions
                                )
                                StudioSection.SOCIAL_MEDIA -> SocialMediaStudioScreen(
                                    defaultLanguage = settings.defaultLanguage,
                                    defaultAspect = settings.defaultAspect,
                                    output = socialOutput,
                                    isBusy = socialBusy,
                                    checklist = checklist,
                                    calendarItems = calendarItems,
                                    onGenerate = viewModel::runSocialMedia,
                                    onToggleChecklist = viewModel::toggleChecklistItem,
                                    onAddCalendar = viewModel::addCalendarItem,
                                    onToggleCalendarStatus = viewModel::toggleCalendarStatus,
                                    onDeleteCalendar = viewModel::deleteCalendarItem
                                )
                                StudioSection.MY_PROJECTS -> MyProjectsScreen(
                                    projects = projects,
                                    selectedProjectId = selectedProjectId,
                                    onSelectProject = viewModel::selectProject,
                                    onDeleteProject = viewModel::deleteProject,
                                    onCreateNew = { viewModel.navigateTo(StudioSection.AI_MANAGER) }
                                )
                                StudioSection.MEDIA_LIBRARY -> MediaLibraryScreen(
                                    assets = mediaAssets,
                                    onImportMedia = viewModel::registerPickedMedia,
                                    onDeleteAsset = viewModel::deleteMediaAsset
                                )
                                StudioSection.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    onUpdateName = viewModel::updateCreatorName,
                                    onUpdateLanguage = viewModel::updateDefaultLanguage,
                                    onUpdateAspect = viewModel::updateDefaultAspect,
                                    onUpdateMode = viewModel::updateAutomationMode,
                                    onResetUsage = viewModel::resetUsageCounters,
                                    onOpenAccount = { viewModel.navigateTo(StudioSection.ACCOUNT) }
                                )
                                StudioSection.ACCOUNT -> {
                                    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
                                    val authError by viewModel.authError.collectAsStateWithLifecycle()
                                    EmailAuthScreen(
                                        settings = settings,
                                        isBusy = authBusy,
                                        authError = authError,
                                        onClearError = viewModel::clearAuthError,
                                        onSignIn = viewModel::signInWithEmail,
                                        onRegister = viewModel::registerWithEmail,
                                        onSignOut = viewModel::signOutAccount
                                    )
                                }
                                StudioSection.HELP -> HelpTutorialsScreen(onNavigate = viewModel::navigateTo)
                            }
                        }
                    }
                }
            }
        }
    }
}
