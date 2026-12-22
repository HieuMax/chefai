package com.chefai.cooking.domain.usecase.home

import javax.inject.Inject

data class HomeUseCase @Inject constructor(
    val getHomeContent: GetHomeContent,
)
