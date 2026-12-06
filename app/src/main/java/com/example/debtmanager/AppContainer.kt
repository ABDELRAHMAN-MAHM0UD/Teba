package com.example.debtmanager.di

import com.example.debtmanager.data.repository.FirebaseDebtRepositoryImpl
import com.example.debtmanager.domain.repository.DebtRepository
import com.example.debtmanager.domain.usecase.DebtUseCases

/** Composition root: the only place that knows the concrete data implementation. */
class AppContainer {
    private val debtRepository: DebtRepository = FirebaseDebtRepositoryImpl()

    val debtUseCases = DebtUseCases(debtRepository)
}
