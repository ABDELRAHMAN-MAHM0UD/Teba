package com.example.debtmanager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.debtmanager.data.repository.FirebaseDebtRepositoryImpl
import com.example.debtmanager.domain.usecase.DebtUseCases
import com.example.debtmanager.presentation.screens.ClientDetailsScreen
import com.example.debtmanager.presentation.screens.DashboardScreen
import com.example.debtmanager.presentation.screens.ExpensesScreen
import com.example.debtmanager.presentation.screens.HomeScreen
import com.example.debtmanager.presentation.screens.LoginScreen
import com.example.debtmanager.presentation.screens.ProfitsScreen
import com.example.debtmanager.presentation.screens.RevenueScreen
import com.example.debtmanager.presentation.viewmodel.MainViewModel
import com.example.shopsystem.ui.theme.ShopSystemTheme

class MainActivity : FragmentActivity() {

    private lateinit var viewModel: MainViewModel

    @Composable
    fun AppNavigation(viewModel: MainViewModel) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "dashboard") {
            composable("dashboard") {
                DashboardScreen(
                    onOpenClients = { navController.navigate("home") },
                    onOpenRevenue = { navController.navigate("revenue")},
                    onOpenExpenses = {navController.navigate("expenses")},
                    onOpenProfits = {navController.navigate("Profits")}

                )
            }
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onClientClick = { clientId ->
                        navController.navigate("details/$clientId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("revenue") {
                RevenueScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("expenses"){
                ExpensesScreen(
                    viewModel = viewModel,
                    onBack = {navController.popBackStack()}
                )
            }
            composable("Profits"){
                ProfitsScreen(
                    viewModel = viewModel,
                    onBack = {navController.popBackStack()}
                )
            }
            composable("details/{clientId}") { backStackEntry ->
                val clientId = backStackEntry.arguments?.getString("clientId") ?: return@composable
                ClientDetailsScreen(
                    clientId = clientId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = FirebaseDebtRepositoryImpl()
        viewModel = MainViewModel(DebtUseCases(repository))

        // الخطوة 1: التحقق من وجود جلسة سابقة
//        if (viewModel.hasSavedSession.value) {
//            // الخطوة 2: طلب البصمة إذا كان المستخدم مسجلاً دخوله
//            authenticateWithBiometrics()
//        }

        // إيقاف البصمة مؤقتاً أثناء الاختبار على المحاكي
        viewModel.onBiometricSuccess()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ShopSystemTheme  {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        val hasSavedSession by viewModel.hasSavedSession.collectAsState()
                        val isAuthenticated by viewModel.isAuthenticated.collectAsState()

                        when {
                            !hasSavedSession -> {
                                LoginScreen(viewModel)
                            }
                            !isAuthenticated -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("التطبيق مقفل بالبصمة")
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(onClick = { authenticateWithBiometrics() }) {
                                            Text("فتح بالبصمة")
                                        }
                                    }
                                }
                            }
                            else -> {
                                AppNavigation(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun authenticateWithBiometrics() {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    viewModel.onBiometricSuccess()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("تأكيد الهوية")
            .setSubtitle("استخدم بصمة الإصبع للدخول إلى حسابات العملاء")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                onOpenClients = { navController.navigate("home") },
                onOpenRevenue = { navController.navigate("revenue") },
                onOpenExpenses = { navController.navigate("expenses") },
                onOpenProfits = { navController.navigate("Profits") }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onClientClick = { clientId ->
                    navController.navigate("details/$clientId")
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable("revenue") {
            RevenueScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("expenses") {
            ExpensesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("details/{clientId}") { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId") ?: return@composable
            ClientDetailsScreen(
                clientId = clientId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}