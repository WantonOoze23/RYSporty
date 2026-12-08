package com.tyshko.rysporty.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.auth.login.LoginScreen
import com.tyshko.rysporty.feature.auth.register.RegisterScreen
import com.tyshko.rysporty.feature.bookmarks.BookmarksScreen
import com.tyshko.rysporty.feature.event.comments.CommentsScreen
import com.tyshko.rysporty.feature.event.details.EventDetailsScreen
import com.tyshko.rysporty.feature.event.editor.EventEditorScreen
import com.tyshko.rysporty.feature.feed.FeedScreen
import com.tyshko.rysporty.feature.friends.FriendsScreen
import com.tyshko.rysporty.feature.landing.LandingScreen
import com.tyshko.rysporty.feature.map.MapScreen
import com.tyshko.rysporty.feature.profile.edit.EditProfileScreen
import com.tyshko.rysporty.feature.profile.reviews.ReviewsScreen
import com.tyshko.rysporty.feature.profile.view.ProfileScreen
import com.tyshko.rysporty.ui.theme.Background
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val sessionViewModel: SessionViewModel = koinViewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Logout or expired session: drop the whole back stack and return to the landing screen
    LaunchedEffect(Unit) {
        sessionViewModel.sessionEnded.collect {
            navController.navigate(Landing) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    fun openMain() = navController.navigate(Feed) {
        popUpTo(navController.graph.id) { inclusive = true }
    }

    fun openEvent(id: Long) = navController.navigate(EventDetails(id))
    fun openUser(id: Long) = navController.navigate(UserProfile(id))

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (currentDestination.isTopLevelTab()) {
                AppBottomBar(
                    currentDestination = currentDestination,
                    onTabClick = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(Feed) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onCreateClick = { navController.navigate(EventEditor()) }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Landing,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        ) {
            composable<Landing> {
                LandingScreen(
                    onLogin = { navController.navigate(Login) },
                    onRegister = { navController.navigate(Register) },
                    onLoggedIn = ::openMain
                )
            }
            composable<Login> {
                LoginScreen(
                    onBack = { navController.popBackStack() },
                    onLoggedIn = ::openMain,
                    onRegisterClick = {
                        navController.navigate(Register) { popUpTo(Landing) }
                    }
                )
            }
            composable<Register> {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    onRegistered = ::openMain,
                    onLoginClick = {
                        navController.navigate(Login) { popUpTo(Landing) }
                    }
                )
            }

            composable<Feed> { FeedScreen(onEventClick = ::openEvent) }
            composable<MapTab> { MapScreen(onEventClick = ::openEvent) }
            composable<Bookmarks> { BookmarksScreen(onEventClick = ::openEvent) }
            composable<MyProfile> {
                ProfileScreen(
                    onBack = null,
                    onEventClick = ::openEvent,
                    onEditProfile = { navController.navigate(EditProfile) },
                    onFriends = { navController.navigate(Friends) },
                    onReviews = { navController.navigate(Reviews(it)) }
                )
            }

            composable<EventDetails> {
                EventDetailsScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(EventEditor(it)) },
                    onComments = { navController.navigate(Comments(it)) },
                    onUserClick = ::openUser
                )
            }
            composable<EventEditor> { entry ->
                val isNew = entry.toRoute<EventEditor>().eventId == EventEditor.NEW_EVENT
                EventEditorScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { eventId, photoUploadFailed ->
                        if (photoUploadFailed) {
                            Toast.makeText(context, R.string.editor_photo_upload_failed, Toast.LENGTH_LONG).show()
                        }
                        navController.popBackStack()
                        // After creating, open the new event; after editing, details reload on return
                        if (isNew) navController.navigate(EventDetails(eventId))
                    }
                )
            }
            composable<Comments> {
                CommentsScreen(onBack = { navController.popBackStack() }, onUserClick = ::openUser)
            }
            composable<UserProfile> {
                ProfileScreen(
                    onBack = { navController.popBackStack() },
                    onEventClick = ::openEvent,
                    onEditProfile = { navController.navigate(EditProfile) },
                    onFriends = { navController.navigate(Friends) },
                    onReviews = { navController.navigate(Reviews(it)) }
                )
            }
            composable<EditProfile> { EditProfileScreen(onBack = { navController.popBackStack() }) }
            composable<Friends> {
                FriendsScreen(onBack = { navController.popBackStack() }, onUserClick = ::openUser)
            }
            composable<Reviews> {
                ReviewsScreen(
                    onBack = { navController.popBackStack() },
                    onUserClick = ::openUser,
                    onEventClick = ::openEvent
                )
            }
        }
    }
}
