package com.saransh.codepulse

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saransh.codepulse.ui.theme.CodePulseTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL


private val Ink = Color(0xFF080B16)
private val SurfaceDark = Color(0xFF111729)
private val SurfaceLight = Color(0xFF18213A)
private val PrimaryText = Color(0xFFF8FAFC)
private val SecondaryText = Color(0xFF8D99B8)
private val Cyan = Color(0xFF67E8F9)
private val Blue = Color(0xFF60A5FA)
private val Violet = Color(0xFFA78BFA)
private val Green = Color(0xFF4ADE80)
private val Orange = Color(0xFFFBBF24)
private val Danger = Color(0xFFFF8A80)

private val Platforms = listOf(
    "GitHub",
    "LeetCode",
    "HackerRank",
    "HackerEarth",
    "Codeforces",
    "AtCoder",
    "CodeChef",
    "GeeksforGeeks",
    "Codewars",
    "Replit"
)



data class GithubProfileData(
    val username: String,
    val name: String,
    val repositories: Int,
    val followers: Int,
    val following: Int
)

data class GithubRepositoryData(
    val name: String,
    val description: String,
    val language: String,
    val stars: Int,
    val forks: Int
)

sealed class GithubState {
    data object Empty : GithubState()
    data object Loading : GithubState()

    data class Success(
        val profile: GithubProfileData,
        val repositories: List<GithubRepositoryData>
    ) : GithubState()

    data class Error(
        val message: String
    ) : GithubState()
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CodePulseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Ink
                ) {
                    var showSplash by remember { mutableStateOf(true) }
                    if (showSplash) {
                        SplashScreen(onTimeout = { showSplash = false })
                    } else {
                        CodePulseApp(applicationContext)
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "splashAlpha"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(1400)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF080B16), Color(0xFF111729), Color(0xFF18213A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alphaAnim.value)
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Cyan, Violet)
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CP",
                    color = Ink,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "CodePulse",
                color = PrimaryText,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Developer Activity Hub",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(36.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = Cyan,
                strokeWidth = 3.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodePulseApp(context: Context) {
    val preferences = remember {
        context.getSharedPreferences(
            "codepulse_preferences",
            Context.MODE_PRIVATE
        )
    }

    var profiles by remember {
        mutableStateOf(loadProfiles(preferences))
    }

    var selectedProfileId by rememberSaveable {
        mutableStateOf(
            preferences.getString(
                "selected_profile_id",
                ""
            ) ?: ""
        )
    }

    var screen by rememberSaveable {
        mutableStateOf("Dashboard")
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    val selectedProfile = profiles.firstOrNull {
        it.id == selectedProfileId
    }

    var githubState by remember {
        mutableStateOf<GithubState>(GithubState.Empty)
    }

    var codeforcesState by remember {
        mutableStateOf<CodeforcesState>(CodeforcesState.Empty)
    }

    var leetcodeState by remember {
        mutableStateOf<LeetCodeState>(LeetCodeState.Empty)
    }

    var codechefState by remember {
        mutableStateOf<CodeChefState>(CodeChefState.Empty)
    }

    var gfgState by remember {
        mutableStateOf<GfgState>(GfgState.Empty)
    }

    var codewarsState by remember {
        mutableStateOf<CodewarsState>(CodewarsState.Empty)
    }

    var refreshTrigger by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(profiles, selectedProfileId) {
        if (selectedProfile == null && profiles.isNotEmpty()) {
            val first = profiles.first()
            selectedProfileId = first.id
            preferences.edit()
                .putString("selected_profile_id", first.id)
                .apply()
        }
    }

    LaunchedEffect(selectedProfileId, profiles, refreshTrigger) {
        githubState = GithubState.Empty
        codeforcesState = CodeforcesState.Empty
        leetcodeState = LeetCodeState.Empty
        codechefState = CodeChefState.Empty
        gfgState = GfgState.Empty
        codewarsState = CodewarsState.Empty

        when (selectedProfile?.platform) {
            "GitHub" -> {
                githubState = GithubState.Loading
                githubState = try {
                    val result = fetchGithubData(selectedProfile.username)
                    GithubState.Success(
                        profile = result.first,
                        repositories = result.second
                    )
                } catch (exception: Exception) {
                    GithubState.Error(
                        exception.message ?: "Could not load GitHub data."
                    )
                }
            }

            "Codeforces" -> {
                codeforcesState = CodeforcesState.Loading
                codeforcesState = fetchCodeforcesData(selectedProfile.username)
            }

            "LeetCode" -> {
                leetcodeState = LeetCodeState.Loading
                leetcodeState = fetchLeetCodeData(selectedProfile.username)
            }

            "CodeChef" -> {
                codechefState = CodeChefState.Loading
                codechefState = fetchCodeChefData(selectedProfile.username)
            }

            "GeeksforGeeks" -> {
                gfgState = GfgState.Loading
                gfgState = fetchGfgData(selectedProfile.username)
            }

            "Codewars" -> {
                codewarsState = CodewarsState.Loading
                codewarsState = fetchCodewarsData(selectedProfile.username)
            }

            else -> {
                // public profile mode
            }
        }
    }

    fun saveProfileList(updated: List<CodingProfile>) {
        profiles = updated
        saveProfiles(preferences, updated)
    }

    fun selectProfile(profile: CodingProfile) {
        selectedProfileId = profile.id

        preferences.edit()
            .putString(
                "selected_profile_id",
                profile.id
            )
            .apply()

        screen = "Dashboard"
    }

    Scaffold(
        containerColor = Ink,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CodePulse",
                            color = PrimaryText,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Developer activity hub",
                            color = SecondaryText,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            screen = "Profiles"
                        }
                    ) {
                        Text(
                            text = "Profiles",
                            color = Cyan
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Ink
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = screen == "Dashboard",
                    onClick = {
                        screen = "Dashboard"
                    },
                    label = {
                        Text("Overview")
                    }
                )

                FilterChip(
                    selected = screen == "Focus",
                    onClick = {
                        screen = "Focus"
                    },
                    label = {
                        Text("Focus")
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (screen) {
                "Dashboard" -> {
                    DashboardScreen(
                        context = context,
                        selectedProfile = selectedProfile,
                        githubState = githubState,
                        codeforcesState = codeforcesState,
                        leetcodeState = leetcodeState,
                        codechefState = codechefState,
                        gfgState = gfgState,
                        codewarsState = codewarsState,
                        onOpenProfiles = {
                            screen = "Profiles"
                        },
                        onRetry = {
                            refreshTrigger++
                        }
                    )
                }

                "Focus" -> {
                    FocusScreen(context)
                }

                "Profiles" -> {
                    ProfilesScreen(
                        context = context,
                        profiles = profiles,
                        selectedProfileId = selectedProfileId,
                        onAddProfile = {
                            showAddDialog = true
                        },
                        onSelectProfile = ::selectProfile,
                        onDeleteProfile = { profile ->
                            val updated = profiles.filterNot {
                                it.id == profile.id
                            }

                            saveProfileList(updated)

                            if (profile.id == selectedProfileId) {
                                val next = updated.firstOrNull()
                                selectedProfileId = next?.id ?: ""

                                preferences.edit()
                                    .putString(
                                        "selected_profile_id",
                                        selectedProfileId
                                    )
                                    .apply()
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddProfileDialog(
            onDismiss = {
                showAddDialog = false
            },
            onAdd = { platform, username ->
                val profile = CodingProfile(
                    platform = platform,
                    username = username.trim()
                )

                val updated = profiles + profile
                saveProfileList(updated)

                if (selectedProfileId.isBlank()) {
                    selectProfile(profile)
                }

                showAddDialog = false
            }
        )
    }
}

@Composable
fun DashboardScreen(
    context: Context,
    selectedProfile: CodingProfile?,
    githubState: GithubState,
    codeforcesState: CodeforcesState,
    leetcodeState: LeetCodeState,
    codechefState: CodeChefState,
    gfgState: GfgState,
    codewarsState: CodewarsState,
    onOpenProfiles: () -> Unit,
    onRetry: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = when {
                    githubState is GithubState.Success -> {
                        "Welcome back, ${
                            githubState.profile.name.ifBlank {
                                githubState.profile.username
                            }
                        }"
                    }

                    codeforcesState is CodeforcesState.Success -> {
                        "Welcome back, ${codeforcesState.user.handle}"
                    }

                    leetcodeState is LeetCodeState.Success -> {
                        "Welcome back, ${leetcodeState.user.username}"
                    }

                    codechefState is CodeChefState.Success -> {
                        "Welcome back, ${codechefState.user.username}"
                    }

                    gfgState is GfgState.Success -> {
                        "Welcome back, ${gfgState.user.username}"
                    }

                    codewarsState is CodewarsState.Success -> {
                        "Welcome back, ${codewarsState.user.username}"
                    }

                    selectedProfile != null -> {
                        "Your ${selectedProfile.platform} dashboard"
                    }

                    else -> {
                        "Build your coding pulse"
                    }
                },
                color = PrimaryText,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = selectedProfile?.let {
                    "Currently viewing ${it.platform}."
                } ?: "Connect your coding identity across platforms.",
                color = SecondaryText,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        item {
            when {
                selectedProfile == null -> {
                    EmptyDashboardCard(onOpenProfiles)
                }

                selectedProfile.platform == "GitHub" -> {
                    GithubDashboardCard(
                        context = context,
                        profile = selectedProfile,
                        state = githubState,
                        onOpenProfiles = onOpenProfiles,
                        onRetry = onRetry
                    )
                }

                selectedProfile.platform == "Codeforces" -> {
                    CodeforcesDashboardCard(
                        context = context,
                        profile = selectedProfile,
                        state = codeforcesState,
                        onOpenProfiles = onOpenProfiles,
                        onRetry = onRetry
                    )
                }

                selectedProfile.platform == "LeetCode" -> {
                    LeetCodeDashboardCard(
                        context = context,
                        profile = selectedProfile,
                        state = leetcodeState,
                        onOpenProfiles = onOpenProfiles,
                        onRetry = onRetry
                    )
                }

                selectedProfile.platform == "CodeChef" -> {
                    CodeChefDashboardCard(
                        context = context,
                        profile = selectedProfile,
                        state = codechefState,
                        onOpenProfiles = onOpenProfiles,
                        onRetry = onRetry
                    )
                }

                selectedProfile.platform == "GeeksforGeeks" -> {
                    GfgDashboardCard(
                        context = context,
                        profile = selectedProfile,
                        state = gfgState,
                        onOpenProfiles = onOpenProfiles,
                        onRetry = onRetry
                    )
                }

                selectedProfile.platform == "Codewars" -> {
                    CodewarsDashboardCard(
                        context = context,
                        profile = selectedProfile,
                        state = codewarsState,
                        onOpenProfiles = onOpenProfiles,
                        onRetry = onRetry
                    )
                }

                else -> {
                    PublicProfileCard(
                        context = context,
                        profile = selectedProfile
                    )
                }
            }
        }

        item {
            FocusSummaryCard(context)
        }

        item {
            Text(
                text = "Profile status",
                color = PrimaryText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            when {
                selectedProfile == null -> {
                    EmptyCard(
                        title = "No profile selected",
                        message = "Add a coding platform profile to begin."
                    )
                }

                selectedProfile.platform == "GitHub" &&
                        githubState is GithubState.Success -> {
                    GithubStatsGrid(githubState.profile)
                }

                selectedProfile.platform == "Codeforces" &&
                        codeforcesState is CodeforcesState.Success -> {
                    CodeforcesStatsGrid(codeforcesState.user)
                }

                selectedProfile.platform == "LeetCode" &&
                        leetcodeState is LeetCodeState.Success -> {
                    LeetCodeStatsGrid(leetcodeState.user)
                }

                selectedProfile.platform == "CodeChef" &&
                        codechefState is CodeChefState.Success -> {
                    CodeChefStatsGrid(codechefState.user)
                }

                selectedProfile.platform == "GeeksforGeeks" &&
                        gfgState is GfgState.Success -> {
                    GfgStatsGrid(gfgState.user)
                }

                selectedProfile.platform == "Codewars" &&
                        codewarsState is CodewarsState.Success -> {
                    CodewarsStatsGrid(codewarsState.user)
                }

                else -> {
                    val stats = createPlatformStats(selectedProfile)
                    PublicProfileStatsGrid(stats)
                }
            }
        }

        item {
            Text(
                text = "Projects and submissions",
                color = PrimaryText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        when {
            selectedProfile?.platform == "GitHub" &&
                    githubState is GithubState.Success -> {
                items(
                    items = githubState.repositories,
                    key = {
                        it.name
                    }
                ) { repository ->
                    GithubRepositoryCard(repository)
                }
            }

            selectedProfile?.platform == "Codeforces" &&
                    codeforcesState is CodeforcesState.Success -> {
                items(
                    items = codeforcesState.submissions,
                    key = {
                        "${it.contestId}-${it.problemName}-${it.verdict}"
                    }
                ) { submission ->
                    CodeforcesSubmissionCard(submission)
                }
            }

            selectedProfile?.platform == "LeetCode" &&
                    leetcodeState is LeetCodeState.Success -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = SurfaceDark
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "LeetCode Problem Breakdown",
                                color = PrimaryText,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Easy: ${leetcodeState.user.easySolved}  •  Medium: ${leetcodeState.user.mediumSolved}  •  Hard: ${leetcodeState.user.hardSolved}",
                                color = Cyan
                            )
                        }
                    }
                }
            }

            else -> {
                item {
                    EmptyCard(
                        title = "Platform activity",
                        message = "Live data is linked. Use 'Open profile' for complete web activity & submission logs."
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun GithubDashboardCard(
    context: Context,
    profile: CodingProfile,
    state: GithubState,
    onOpenProfiles: () -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        GithubState.Empty -> {
            EmptyDashboardCard(onOpenProfiles)
        }

        GithubState.Loading -> {
            LoadingCard("Loading live GitHub data...")
        }

        is GithubState.Error -> {
            ErrorCard(
                message = state.message,
                onRetry = onRetry,
                onProfiles = onOpenProfiles
            )
        }

        is GithubState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF102D2A)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileBubble(
                            text = state.profile.username.take(2),
                            color = Green
                        )

                        Column(
                            modifier = Modifier.padding(start = 14.dp)
                        ) {
                            Text(
                                text = "GitHub connected",
                                color = Green,
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = state.profile.name.ifBlank {
                                    state.profile.username
                                },
                                color = PrimaryText,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "@${state.profile.username}",
                                color = Color(0xFF9DE9C6)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            openCodingProfile(
                                context,
                                profile
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open GitHub profile")
                    }
                }
            }
        }
    }
}

@Composable
fun CodeforcesDashboardCard(
    context: Context,
    profile: CodingProfile,
    state: CodeforcesState,
    onOpenProfiles: () -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        CodeforcesState.Empty -> {
            EmptyDashboardCard(onOpenProfiles)
        }

        CodeforcesState.Loading -> {
            LoadingCard("Loading live Codeforces data...")
        }

        is CodeforcesState.Error -> {
            ErrorCard(
                message = state.message,
                onRetry = onRetry,
                onProfiles = onOpenProfiles
            )
        }

        is CodeforcesState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF211C3A)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileBubble(
                            text = "CF",
                            color = Violet
                        )

                        Column(
                            modifier = Modifier.padding(start = 14.dp)
                        ) {
                            Text(
                                text = "Codeforces connected",
                                color = Violet,
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = state.user.handle,
                                color = PrimaryText,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Current rank: ${state.user.rank}",
                                color = Color(0xFFD8C8FF)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Current rating: ${state.user.rating}",
                        color = Cyan,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Current rank: ${state.user.rank}",
                        color = PrimaryText,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Text(
                        text = "Maximum rating: ${state.user.maxRating}",
                        color = Green,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Text(
                        text = "Maximum rank: ${state.user.maxRank}",
                        color = Orange,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            openCodingProfile(
                                context,
                                profile
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Codeforces profile")
                    }
                }
            }
        }
    }
}

@Composable
fun PublicProfileCard(
    context: Context,
    profile: CodingProfile
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF211C3A)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileBubble(
                    text = profile.platform.take(2),
                    color = Violet
                )

                Column(
                    modifier = Modifier.padding(start = 14.dp)
                ) {
                    Text(
                        text = profile.platform,
                        color = Violet,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = "@${profile.username}",
                        color = PrimaryText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Public profile connected. Live adapter pending.",
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    openCodingProfile(
                        context,
                        profile
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open ${profile.platform} profile")
            }
        }
    }
}

@Composable
fun CodeforcesStatsGrid(
    user: CodeforcesUser
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                value = user.rating.toString(),
                label = "Current rating",
                color = Cyan,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                value = user.rank,
                label = "Current rank",
                color = Violet,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                value = user.maxRating.toString(),
                label = "Maximum rating",
                color = Green,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                value = user.maxRank,
                label = "Maximum rank",
                color = Orange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun GithubStatsGrid(
    profile: GithubProfileData
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                value = profile.repositories.toString(),
                label = "Repositories",
                color = Cyan,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                value = profile.followers.toString(),
                label = "Followers",
                color = Green,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                value = profile.following.toString(),
                label = "Following",
                color = Violet,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                value = "LIVE",
                label = "Data status",
                color = Orange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun LeetCodeDashboardCard(
    context: Context,
    profile: CodingProfile,
    state: LeetCodeState,
    onOpenProfiles: () -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        LeetCodeState.Empty -> EmptyDashboardCard(onOpenProfiles)
        LeetCodeState.Loading -> LoadingCard("Loading live LeetCode data...")
        is LeetCodeState.Error -> ErrorCard(message = state.message, onRetry = onRetry, onProfiles = onOpenProfiles)
        is LeetCodeState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2310))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileBubble(text = "LC", color = Orange)
                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text(text = "LeetCode connected", color = Orange, style = MaterialTheme.typography.labelMedium)
                            Text(text = "@${state.user.username}", color = PrimaryText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(text = "Rank: #${if (state.user.ranking > 0) state.user.ranking else "N/A"}", color = Color(0xFFFDE68A))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Total Solved: ${state.user.totalSolved}", color = Cyan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(onClick = { openCodingProfile(context, profile) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Open LeetCode profile")
                    }
                }
            }
        }
    }
}

@Composable
fun LeetCodeStatsGrid(user: LeetCodeUserData) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.totalSolved.toString(), label = "Total Solved", color = Cyan, modifier = Modifier.weight(1f))
            StatCard(value = if (user.ranking > 0) "#${user.ranking}" else "N/A", label = "Global Rank", color = Orange, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.easySolved.toString(), label = "Easy", color = Green, modifier = Modifier.weight(1f))
            StatCard(value = user.mediumSolved.toString(), label = "Medium", color = Orange, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.hardSolved.toString(), label = "Hard", color = Danger, modifier = Modifier.weight(1f))
            StatCard(value = if (user.acceptanceRate > 0) "${user.acceptanceRate}%" else "LIVE", label = "Acceptance", color = Violet, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CodeChefDashboardCard(
    context: Context,
    profile: CodingProfile,
    state: CodeChefState,
    onOpenProfiles: () -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        CodeChefState.Empty -> EmptyDashboardCard(onOpenProfiles)
        CodeChefState.Loading -> LoadingCard("Loading live CodeChef data...")
        is CodeChefState.Error -> ErrorCard(message = state.message, onRetry = onRetry, onProfiles = onOpenProfiles)
        is CodeChefState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF331E1E))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileBubble(text = "CC", color = Orange)
                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text(text = "CodeChef connected", color = Orange, style = MaterialTheme.typography.labelMedium)
                            Text(text = "@${state.user.username}", color = PrimaryText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(text = "Rating: ${state.user.rating} (${state.user.stars})", color = Color(0xFFFDE68A))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(onClick = { openCodingProfile(context, profile) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Open CodeChef profile")
                    }
                }
            }
        }
    }
}

@Composable
fun CodeChefStatsGrid(user: CodeChefUserData) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.rating.toString(), label = "Current Rating", color = Cyan, modifier = Modifier.weight(1f))
            StatCard(value = user.stars, label = "Stars", color = Orange, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.globalRank, label = "Global Rank", color = Violet, modifier = Modifier.weight(1f))
            StatCard(value = user.countryRank, label = "Country Rank", color = Green, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun GfgDashboardCard(
    context: Context,
    profile: CodingProfile,
    state: GfgState,
    onOpenProfiles: () -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        GfgState.Empty -> EmptyDashboardCard(onOpenProfiles)
        GfgState.Loading -> LoadingCard("Loading live GeeksforGeeks data...")
        is GfgState.Error -> ErrorCard(message = state.message, onRetry = onRetry, onProfiles = onOpenProfiles)
        is GfgState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF102D1E))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileBubble(text = "GFG", color = Green)
                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text(text = "GeeksforGeeks connected", color = Green, style = MaterialTheme.typography.labelMedium)
                            Text(text = "@${state.user.username}", color = PrimaryText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(text = "Coding Score: ${state.user.codingScore}", color = Color(0xFF9DE9C6))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(onClick = { openCodingProfile(context, profile) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Open GeeksforGeeks profile")
                    }
                }
            }
        }
    }
}

@Composable
fun GfgStatsGrid(user: GfgUserData) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.problemsSolved.toString(), label = "Problems Solved", color = Cyan, modifier = Modifier.weight(1f))
            StatCard(value = user.codingScore.toString(), label = "Coding Score", color = Green, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.rank, label = "Rank", color = Orange, modifier = Modifier.weight(1f))
            StatCard(value = "LIVE", label = "Status", color = Violet, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CodewarsDashboardCard(
    context: Context,
    profile: CodingProfile,
    state: CodewarsState,
    onOpenProfiles: () -> Unit,
    onRetry: () -> Unit
) {
    when (state) {
        CodewarsState.Empty -> EmptyDashboardCard(onOpenProfiles)
        CodewarsState.Loading -> LoadingCard("Loading live Codewars data...")
        is CodewarsState.Error -> ErrorCard(message = state.message, onRetry = onRetry, onProfiles = onOpenProfiles)
        is CodewarsState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3B1D1D))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileBubble(text = "CW", color = Danger)
                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text(text = "Codewars connected", color = Danger, style = MaterialTheme.typography.labelMedium)
                            Text(text = "@${state.user.username}", color = PrimaryText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(text = "Rank: ${state.user.rank}", color = Color(0xFFFFB4AB))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(onClick = { openCodingProfile(context, profile) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Open Codewars profile")
                    }
                }
            }
        }
    }
}

@Composable
fun CodewarsStatsGrid(user: CodewarsUserData) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.honor.toString(), label = "Honor", color = Cyan, modifier = Modifier.weight(1f))
            StatCard(value = user.rank, label = "Rank", color = Danger, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = user.totalCompleted.toString(), label = "Completed Katas", color = Green, modifier = Modifier.weight(1f))
            StatCard(value = "LIVE", label = "Status", color = Orange, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun PublicProfileStatsGrid(stats: PlatformStats) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(value = stats.status.name, label = "Data Status", color = Violet, modifier = Modifier.weight(1f))
            StatCard(value = stats.username, label = "Username", color = Cyan, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun StatCard(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF131B31)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, CircleShape)
                )
                Text(
                    text = label.uppercase(),
                    color = SecondaryText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                color = PrimaryText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun CodeforcesSubmissionCard(
    submission: CodeforcesSubmission
) {
    val accepted = submission.verdict == "OK"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF131B31)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = if (accepted) Green.copy(alpha = 0.15f) else Danger.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (accepted) "✓" else "✕",
                    color = if (accepted) Green else Danger,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = submission.problemName,
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = submission.verdict,
                        color = if (accepted) Green else Danger,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = "•",
                        color = SecondaryText
                    )

                    Text(
                        text = submission.programmingLanguage,
                        color = SecondaryText,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun GithubRepositoryCard(
    repository: GithubRepositoryData
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF131B31)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = repository.name,
                    color = PrimaryText,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Cyan.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = repository.language.ifBlank { "Code" },
                        color = Cyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (repository.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = repository.description,
                    color = SecondaryText,
                    maxLines = 2,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "★ ${repository.stars}",
                    color = Orange,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Forks ${repository.forks}",
                    color = Blue,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ProfileBubble(
    text: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(
                color = color,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            color = Color(0xFF07111A),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ProfilesScreen(
    context: Context,
    profiles: List<CodingProfile>,
    selectedProfileId: String,
    onAddProfile: () -> Unit,
    onSelectProfile: (CodingProfile) -> Unit,
    onDeleteProfile: (CodingProfile) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Your profiles",
            color = PrimaryText,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Switch between your coding identities.",
            color = SecondaryText,
            modifier = Modifier.padding(top = 6.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onAddProfile,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add coding profile")
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (profiles.isEmpty()) {
            EmptyCard(
                title = "No profiles yet",
                message = "Add GitHub or Codeforces to begin."
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = profiles,
                    key = {
                        it.id
                    }
                ) { profile ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (
                                profile.id == selectedProfileId
                            ) {
                                Color(0xFF102D2A)
                            } else {
                                SurfaceDark
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileBubble(
                                text = profile.platform.take(2),
                                color = if (
                                    profile.platform == "GitHub"
                                ) {
                                    Green
                                } else {
                                    Violet
                                }
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp)
                            ) {
                                Text(
                                    text = profile.platform,
                                    color = PrimaryText,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "@${profile.username}",
                                    color = SecondaryText
                                )

                                if (
                                    profile.id == selectedProfileId
                                ) {
                                    Text(
                                        text = "Active profile",
                                        color = Green,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                TextButton(
                                    onClick = {
                                        onSelectProfile(profile)
                                    }
                                ) {
                                    Text(
                                        text = "Open",
                                        color = Cyan
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        openCodingProfile(
                                            context,
                                            profile
                                        )
                                    }
                                ) {
                                    Text(
                                        text = "Web",
                                        color = Blue
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        onDeleteProfile(profile)
                                    }
                                ) {
                                    Text(
                                        text = "Delete",
                                        color = Danger
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProfileDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var selectedPlatform by remember {
        mutableStateOf("GitHub")
    }

    var username by remember {
        mutableStateOf("")
    }

    var search by remember {
        mutableStateOf("")
    }

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val filteredPlatforms = Platforms.filter {
        it.contains(
            other = search,
            ignoreCase = true
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add coding profile")
        },
        text = {
            Column {
                OutlinedButton(
                    onClick = {
                        menuExpanded = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Choose platform: $selectedPlatform")
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    },
                    modifier = Modifier.fillMaxWidth(0.88f)
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = {
                            search = it
                        },
                        label = {
                            Text("Search platform")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )

                    filteredPlatforms.forEach { platform ->
                        DropdownMenuItem(
                            text = {
                                Text(platform)
                            },
                            onClick = {
                                selectedPlatform = platform
                                search = ""
                                menuExpanded = false
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                    },
                    label = {
                        Text("$selectedPlatform username")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "GitHub and Codeforces have live data. Other platforms open their public profile pages.",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        selectedPlatform,
                        username.trim()
                    )
                },
                enabled = username.isNotBlank()
            ) {
                Text("Save profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun FocusSummaryCard(
    context: Context
) {
    val preferences = remember(context) {
        context.getSharedPreferences(
            "codepulse_preferences",
            Context.MODE_PRIVATE
        )
    }

    val seconds = preferences.getInt(
        "focus_seconds",
        0
    )

    val minutes = seconds / 60

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF211C3A)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                progress = {
                    (seconds / 3600f).coerceIn(0f, 1f)
                },
                modifier = Modifier.size(68.dp),
                color = Violet,
                trackColor = Violet.copy(alpha = 0.16f),
                strokeWidth = 8.dp
            )

            Column(
                modifier = Modifier.padding(start = 16.dp)
            ) {
                Text(
                    text = "Focus time",
                    color = PrimaryText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (seconds == 0) {
                        "Start your first coding session."
                    } else {
                        "$minutes minutes recorded on this phone."
                    },
                    color = Color(0xFFD8C8FF),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun FocusScreen(
    context: Context
) {
    val preferences = remember {
        context.getSharedPreferences(
            "codepulse_preferences",
            Context.MODE_PRIVATE
        )
    }

    var seconds by rememberSaveable {
        mutableIntStateOf(
            preferences.getInt(
                "focus_seconds",
                0
            )
        )
    }

    var isRunning by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000)
            seconds++

            preferences.edit()
                .putInt(
                    "focus_seconds",
                    seconds
                )
                .apply()
        }
    }

    val minutes = seconds / 60
    val remainingSeconds = seconds % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Focus mode",
            color = PrimaryText,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Track time spent actually coding.",
            color = SecondaryText,
            modifier = Modifier.padding(top = 7.dp)
        )

        Spacer(modifier = Modifier.height(45.dp))

        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF211C3A)
            )
        ) {
            Column(
                modifier = Modifier.padding(42.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = String.format(
                        "%02d:%02d",
                        minutes,
                        remainingSeconds
                    ),
                    color = Violet,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "focused time",
                    color = SecondaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {
                isRunning = !isRunning
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isRunning) {
                    "Pause session"
                } else {
                    "Start coding"
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                isRunning = false
                seconds = 0

                preferences.edit()
                    .putInt(
                        "focus_seconds",
                        0
                    )
                    .apply()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset timer")
        }
    }
}



@Composable
fun LoadingCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = Cyan,
                strokeWidth = 3.dp
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = message,
                color = PrimaryText
            )
        }
    }
}

@Composable
fun ErrorCard(
    message: String,
    onRetry: () -> Unit,
    onProfiles: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF3A1D2A)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Text(
                text = "Could not load live data",
                color = PrimaryText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                color = Color(0xFFFFB4AB)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onRetry) {
                    Text("Retry")
                }

                OutlinedButton(onClick = onProfiles) {
                    Text("Profiles")
                }
            }
        }
    }
}

@Composable
fun EmptyDashboardCard(
    onOpenProfiles: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Text(
                text = "Connect your first profile",
                color = PrimaryText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Add a coding platform username to start building your dashboard.",
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onOpenProfiles) {
                Text("Add profile")
            }
        }
    }
}

@Composable
fun EmptyCard(
    title: String,
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = title,
                color = PrimaryText,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = message,
                color = SecondaryText
            )
        }
    }
}

private suspend fun fetchGithubData(
    username: String
): Pair<GithubProfileData, List<GithubRepositoryData>> {
    return withContext(Dispatchers.IO) {
        val cleanUsername = username.trim()

        val profileJson = JSONObject(
            githubRequest(
                "https://api.github.com/users/$cleanUsername"
            )
        )

        val repositoryJson = JSONArray(
            githubRequest(
                "https://api.github.com/users/$cleanUsername/repos?sort=updated&per_page=10"
            )
        )

        val rawName = profileJson.optString("name", "")
        val name = if (rawName.isBlank() || rawName == "null") "" else rawName

        val profile = GithubProfileData(
            username = profileJson.optString("login"),
            name = name,
            repositories = profileJson.optInt("public_repos"),
            followers = profileJson.optInt("followers"),
            following = profileJson.optInt("following")
        )

        val repositories = mutableListOf<GithubRepositoryData>()

        for (index in 0 until repositoryJson.length()) {
            val item = repositoryJson.getJSONObject(index)

            repositories.add(
                GithubRepositoryData(
                    name = item.optString("name"),
                    description = item.optString("description"),
                    language = item.optString("language"),
                    stars = item.optInt("stargazers_count"),
                    forks = item.optInt("forks_count")
                )
            )
        }

        Pair(profile, repositories)
    }
}

private fun githubRequest(
    endpoint: String
): String {
    val connection = URL(endpoint)
        .openConnection() as HttpURLConnection

    return try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        connection.setRequestProperty(
            "Accept",
            "application/vnd.github+json"
        )
        connection.setRequestProperty(
            "User-Agent",
            "CodePulse-Android"
        )

        when (connection.responseCode) {
            HttpURLConnection.HTTP_NOT_FOUND -> {
                throw Exception("GitHub username was not found.")
            }

            HttpURLConnection.HTTP_FORBIDDEN -> {
                throw Exception("GitHub rate limit reached.")
            }

            in 200..299 -> {
                connection.inputStream
                    .bufferedReader()
                    .use { reader -> reader.readText() }
            }

            else -> {
                throw Exception(
                    "GitHub returned error ${connection.responseCode}."
                )
            }
        }
    } finally {
        connection.disconnect()
    }
}

private fun loadProfiles(
    preferences: SharedPreferences
): List<CodingProfile> {
    val saved = preferences.getString(
        "saved_profiles",
        null
    ) ?: return emptyList()

    return try {
        val array = JSONArray(saved)

        List(array.length()) { index ->
            val item = array.getJSONObject(index)

            CodingProfile(
                id = item.getString("id"),
                platform = item.getString("platform"),
                username = item.getString("username")
            )
        }
    } catch (exception: Exception) {
        emptyList()
    }
}

private fun saveProfiles(
    preferences: SharedPreferences,
    profiles: List<CodingProfile>
) {
    val array = JSONArray()

    profiles.forEach { profile ->
        array.put(
            JSONObject().apply {
                put("id", profile.id)
                put("platform", profile.platform)
                put("username", profile.username)
            }
        )
    }

    preferences.edit()
        .putString(
            "saved_profiles",
            array.toString()
        )
        .apply()
}