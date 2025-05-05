package com.example.money.di

import android.app.Application
import com.example.money.data.repository.ExpenseRepository
import com.example.money.data.repository.SmsExpenseRepository
import com.example.money.viewmodels.*
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // Repositories
    single<ExpenseRepository> { SmsExpenseRepository(androidContext()) }

        // ViewModels
    viewModel { ExpensesViewModel(get(), get()) }
    viewModel { OnboardingViewModel(androidContext() as Application) }
    viewModel { CurrencyViewModel(androidContext() as Application) }
    viewModel { AddViewModel() }
    viewModel { AnalyticsViewModel() }
    viewModel { KeywordMappingViewModel() }
    viewModel { SpendingViewModel(get()) }
    viewModel { DashboardViewModel(get()) }
    viewModel{CategoriesViewModel()}
}
