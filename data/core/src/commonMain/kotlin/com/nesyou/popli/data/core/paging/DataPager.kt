package com.nesyou.popli.data.core.paging

import androidx.paging.Pager

//
// Created by Youness Lagmah on 10/24/26.
//

fun interface DataPager<T : Any> {

    operator fun invoke(): Pager<Int, T>

}