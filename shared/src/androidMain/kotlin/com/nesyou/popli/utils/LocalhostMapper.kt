package com.nesyou.popli.utils

import coil3.map.Mapper
import coil3.request.Options

//
// Created by Youness Lagmah on 10/22/26.
//

class LocalhostMapper : Mapper<String, String> {
    override fun map(data: String, options: Options): String {
        return data
            .replace("://localhost", "://10.0.2.2")
            .replace("://127.0.0.1", "://10.0.2.2")
    }
}
