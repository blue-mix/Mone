package com.example.money.pages.OnboardingScreens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.money.R
import com.example.money.components.navigation.Routes
import com.example.money.viewmodels.OnboardingViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.getViewModel

@Composable
fun OnBoardingScreen(
    navController: NavController,
    onboardingViewModel: OnboardingViewModel = getViewModel(),
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> OnBoardingPage(
                        imageRes = R.drawable.sc2wob,
                        title = "Your Finances.\nTracked Smartly",
                        description = "Securely log expenses from your SMS. All data stays on your phone.",
                        onButtonClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        button_text = "Let's Get Started",
                        currentPage = pagerState.currentPage,
                        totalPages = pagerState.pageCount
                    )

                    1 -> PermissionRequestPage(

                        onPermissionGranted = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        })

                    2 -> OnBoardingPage(
                        imageRes = R.drawable.laswob,
                        title = "No Servers.\nTo Tracking",
                        description = "Your data never leaves your device. We only read bank SMS — not chats.",
                        onButtonClick = {
                            coroutineScope.launch {
                                onboardingViewModel.markOnboardingCompleted()
                                navController.navigate(Routes.Expenses.route) {
                                    popUpTo(Routes.Onboarding.route) { inclusive = true }
                                }
                            }
                        },
                        button_text = "Continue",
                        currentPage = pagerState.currentPage,
                        totalPages = pagerState.pageCount
                    )

                }
            }
        }
    }
}
