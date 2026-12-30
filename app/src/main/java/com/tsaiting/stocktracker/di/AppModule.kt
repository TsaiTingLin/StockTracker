package com.tsaiting.stocktracker.di

import com.tsaiting.stocktracker.data.remote.StockRemoteDataSource
import com.tsaiting.stocktracker.data.remote.TwseApi
import com.tsaiting.stocktracker.data.remote.TwseApiFactory
import com.tsaiting.stocktracker.data.repository.StockRepositoryImpl
import com.tsaiting.stocktracker.domain.repository.StockRepository
import org.koin.dsl.module

val appModule = module {
    single<TwseApi> { TwseApiFactory.create() }
    single { StockRemoteDataSource(get()) }
    single<StockRepository> { StockRepositoryImpl(get()) }
}
