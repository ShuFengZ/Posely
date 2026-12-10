package com.example.posely.nav

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.posely.data.PoseLibrary
import com.example.posely.ui.camera.CameraScreen
import com.example.posely.ui.compare.CompareScreen
import com.example.posely.ui.library.PoseLibraryScreen
import com.example.posely.ui.theme.SystemBarIcons

private const val ROUTE_LIBRARY = "library"
private const val ROUTE_CAMERA = "camera/{poseId}"
private const val ROUTE_COMPARE = "compare/{poseId}"

@Composable
fun PoselyNavHost() {
    val navController = rememberNavController()

    // 成片 Uri 体量小，用 rememberSaveable 存字符串即可，避免在路由里编码转义
    var lastCaptureUri by rememberSaveable { mutableStateOf<String?>(null) }

    // 状态栏图标明暗统一在这里决定：路由切换时两个页面会短暂共存，
    // 放在各自页面里设置会互相覆盖。
    val backStackEntry by navController.currentBackStackEntryAsState()
    SystemBarIcons(darkIcons = backStackEntry?.destination?.route == ROUTE_LIBRARY)

    NavHost(navController = navController, startDestination = ROUTE_LIBRARY) {
        composable(ROUTE_LIBRARY) {
            PoseLibraryScreen(
                onPoseClick = { pose -> navController.navigate("camera/${pose.id}") }
            )
        }

        composable(
            route = ROUTE_CAMERA,
            arguments = listOf(navArgument("poseId") { type = NavType.StringType }),
        ) { entry ->
            val poseId = entry.arguments?.getString("poseId").orEmpty()
            val pose = PoseLibrary.byId(poseId)

            if (pose == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                CameraScreen(
                    pose = pose,
                    onBack = { navController.popBackStack() },
                    onCaptured = { uri ->
                        lastCaptureUri = uri.toString()
                        navController.navigate("compare/$poseId")
                    },
                )
            }
        }

        composable(
            route = ROUTE_COMPARE,
            arguments = listOf(navArgument("poseId") { type = NavType.StringType }),
        ) { entry ->
            val poseId = entry.arguments?.getString("poseId").orEmpty()
            val pose = PoseLibrary.byId(poseId)
            val uriString = lastCaptureUri

            if (pose == null || uriString == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                CompareScreen(
                    pose = pose,
                    photoUri = Uri.parse(uriString),
                    onBack = { navController.popBackStack() },
                    onDone = {
                        navController.popBackStack(ROUTE_LIBRARY, inclusive = false)
                    },
                )
            }
        }
    }
}
