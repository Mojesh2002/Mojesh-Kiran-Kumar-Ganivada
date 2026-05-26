package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.WorkSyncRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize local Room database systems
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = WorkSyncRepository(database.workSyncDao())
        val factory = WorkSyncViewModelFactory(repository)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val mainViewModel: WorkSyncViewModel = viewModel(factory = factory)

                    NavHost(
                        navController = navController,
                        startDestination = "companies"
                    ) {
                        composable("companies") {
                            CompanyListScreen(
                                viewModel = mainViewModel,
                                onCompanyClick = { company ->
                                    mainViewModel.selectCompany(company.id)
                                    navController.navigate("workspace")
                                }
                            )
                        }
                        composable("workspace") {
                            CompanyWorkspaceScreen(
                                viewModel = mainViewModel,
                                onBack = {
                                    navController.popBackStack()
                                },
                                onColleagueClick = { colleague ->
                                    mainViewModel.openColleagueChat(colleague.id)
                                    navController.navigate("chat")
                                }
                            )
                        }
                        composable("chat") {
                            ChatScreen(
                                viewModel = mainViewModel,
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
