/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.lunchtray.datasource

import com.example.lunchtray.model.MenuItem.AccompanimentItem
import com.example.lunchtray.model.MenuItem.EntreeItem
import com.example.lunchtray.model.MenuItem.SideDishItem

/**
 * Map of available menu items to be displayed in the menu fragments.
 */
object DataSource {

    val entreeMenuItems = listOf(
        EntreeItem(
            name = "Цветная капуста",
            description = "Целиком цветная капуста, маринованная, запечённая и обжаренная во фритюре",
            price = 7.00,
        ),
        EntreeItem(
            name = "Чили с тремя видами фасоли",
            description = "Чёрная фасоль, красная фасоль и кидни, томлёные с луком",
            price = 4.00,
        ),
        EntreeItem(
            name = "Паста с грибами",
            description = "Паста пенне, грибы, базилик и томаты черри, обжаренные с чесноком " +
                    "в оливковом масле",
            price = 5.50,
        ),
        EntreeItem(
            name = "Острая сковорода с чёрной фасолью",
            description = "Сезонные овощи, чёрная фасоль и фирменная смесь специй; подаётся с " +
                    "авокадо и маринованным луком",
            price = 5.50,
        )
    )

    val sideDishMenuItems = listOf(
        SideDishItem(
            name = "Летний салат",
            description = "Томаты, листья салата, персики, авокадо и бальзамическая заправка",
            price = 2.50,
        ),
        SideDishItem(
            name = "Крем-суп из тыквы",
            description = "Запечённая мускатная тыква, запечённый перец и масло чили",
            price = 3.00,
        ),
        SideDishItem(
            name = "Пряный картофель",
            description = "Молодой картофель, запечённый и обжаренный с фирменной смесью специй",
            price = 2.00,
        ),
        SideDishItem(
            name = "Рис с кокосом",
            description = "Рис, кокосовое молоко, лайм и сахар",
            price = 1.50,
        )
    )

    val accompanimentMenuItems = listOf(
        AccompanimentItem(
            name = "Обеденная булочка",
            description = "Свежеиспечённая булочка собственного приготовления",
            price = 0.50,
        ),
        AccompanimentItem(
            name = "Лесные ягоды",
            description = "Клубника, голубика, малина и черника",
            price = 1.00,
        ),
        AccompanimentItem(
            name = "Маринованные овощи",
            description = "Маринованные огурцы и морковь собственного приготовления",
            price = 0.50,
        )
    )
}
