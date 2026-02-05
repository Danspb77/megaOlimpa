package com.dev.phys.data.repository

import com.dev.phys.domain.model.Exchange

interface ExchangeRepository {
    suspend fun getExchanges(): Result<List<Exchange>>
}
