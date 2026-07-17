package com.banglatrac.tmss.di

import com.banglatrac.tmss.data.repository.FakeAuthRepository
import com.banglatrac.tmss.data.repository.FakeRequisitionRepository
import com.banglatrac.tmss.domain.repository.AuthRepository
import com.banglatrac.tmss.domain.repository.RequisitionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Bindings point at the Fake* implementations until real endpoints exist. Swapping to a
 * Retrofit-backed AuthRepository/RequisitionRepository here is the only change needed later —
 * use cases, ViewModels, and screens depend on the domain interfaces, not these impls.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FakeAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindRequisitionRepository(impl: FakeRequisitionRepository): RequisitionRepository
}
