package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.repositori.AplikasiKatalog
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin

@Composable
fun HostNavigasi(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val app = LocalContext.current.applicationContext as AplikasiKatalog
    val startRoute =
        if (app.container.tokenStore.token.isNullOrEmpty()) DestinasiLogin.route
        else DestinasiHome.route

    val keLogin: () -> Unit = {
        navController.navigate(DestinasiLogin.route) { popUpTo(0) }
    }

    NavHost(navController = navController, startDestination = startRoute, modifier = modifier) {

        composable(DestinasiLogin.route) {
            HalamanLogin(onLoginSukses = {
                navController.navigate(DestinasiHome.route) {
                    popUpTo(DestinasiLogin.route) { inclusive = true }
                }
            })
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToDetail = { id -> navController.navigate("${DestinasiDetail.route}/$id") },
                onLogout = keLogin
            )
        }

        composable(DestinasiEntry.route) {
            HalamanEntry(navigateBack = { navController.popBackStack() })
        }

        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanDetail(
                navigateToEditItem = { id -> navController.navigate("${DestinasiEdit.route}/$id") },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanEdit(navigateBack = { navController.popBackStack() })
        }
    }
}