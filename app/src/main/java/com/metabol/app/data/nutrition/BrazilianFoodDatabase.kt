package com.metabol.app.data.nutrition

import com.metabol.app.data.nutrition.PortionUnit.CAN
import com.metabol.app.data.nutrition.PortionUnit.CUP
import com.metabol.app.data.nutrition.PortionUnit.FILLET
import com.metabol.app.data.nutrition.PortionUnit.GLASS
import com.metabol.app.data.nutrition.PortionUnit.LADLE
import com.metabol.app.data.nutrition.PortionUnit.PIECE
import com.metabol.app.data.nutrition.PortionUnit.PORTION
import com.metabol.app.data.nutrition.PortionUnit.SCOOP
import com.metabol.app.data.nutrition.PortionUnit.SLICE
import com.metabol.app.data.nutrition.PortionUnit.TBSP
import com.metabol.app.data.nutrition.PortionUnit.TSP
import com.metabol.app.data.nutrition.PortionUnit.UNIT
import com.metabol.app.domain.model.FoodCategory.BAKERY
import com.metabol.app.domain.model.FoodCategory.BEVERAGE
import com.metabol.app.domain.model.FoodCategory.DAIRY
import com.metabol.app.domain.model.FoodCategory.EGG
import com.metabol.app.domain.model.FoodCategory.FAT_OIL
import com.metabol.app.domain.model.FoodCategory.FISH
import com.metabol.app.domain.model.FoodCategory.FRUIT
import com.metabol.app.domain.model.FoodCategory.GRAIN_STARCH
import com.metabol.app.domain.model.FoodCategory.LEGUME
import com.metabol.app.domain.model.FoodCategory.MEAT
import com.metabol.app.domain.model.FoodCategory.NUTS
import com.metabol.app.domain.model.FoodCategory.SNACK
import com.metabol.app.domain.model.FoodCategory.SUGARY_DRINK
import com.metabol.app.domain.model.FoodCategory.SWEET
import com.metabol.app.domain.model.FoodCategory.TUBER
import com.metabol.app.domain.model.FoodCategory.VEGETABLE

/**
 * Base local estruturada de alimentos brasileiros (funciona 100% offline).
 * Valores por 100 g/ml: kcal, carboidratos, fibras, proteínas, gorduras, IG, FII.
 */
object BrazilianFoodDatabase {

    val foods: List<FoodData> = listOf(
        // ---------- Pães, massas e cereais ----------
        FoodData("pao_queijo", "Pão de queijo", listOf("pao de queijo", "paozinho de queijo", "chipa"),
            363.0, 34.2, 0.6, 5.1, 24.6, 63, 85, BAKERY, UNIT, mapOf(UNIT to 25.0, PORTION to 100.0),
            containsDairy = true, estimated = true),
        FoodData("pao_frances", "Pão francês", listOf("pao frances", "pao", "paozinho", "pao de sal", "cacetinho", "pao carioca"),
            300.0, 58.6, 2.3, 8.0, 3.1, 95, 100, BAKERY, UNIT, mapOf(UNIT to 50.0)),
        FoodData("pao_forma", "Pão de forma", listOf("pao de forma", "pao branco", "torrada"),
            253.0, 49.0, 2.3, 9.4, 2.7, 70, 100, BAKERY, SLICE, mapOf(SLICE to 25.0, UNIT to 25.0)),
        FoodData("pao_integral", "Pão integral", listOf("pao integral", "pao de forma integral"),
            253.0, 49.9, 6.9, 9.4, 3.7, 51, 96, BAKERY, SLICE, mapOf(SLICE to 25.0, UNIT to 25.0)),
        FoodData("tapioca", "Tapioca", listOf("tapioca", "beiju", "goma de tapioca"),
            240.0, 59.0, 0.3, 0.0, 0.0, 85, 100, GRAIN_STARCH, UNIT, mapOf(UNIT to 60.0, TBSP to 20.0),
            estimated = true),
        FoodData("cuscuz", "Cuscuz de milho", listOf("cuscuz", "cuscuz de milho", "cuscuz nordestino"),
            113.0, 25.3, 2.1, 2.2, 0.7, 70, 75, GRAIN_STARCH, PORTION, mapOf(PORTION to 150.0, SLICE to 80.0, TBSP to 25.0),
            estimated = true),
        FoodData("arroz_branco", "Arroz branco", listOf("arroz", "arroz branco"),
            128.0, 28.1, 1.6, 2.5, 0.2, 73, 79, GRAIN_STARCH, PORTION,
            mapOf(PORTION to 150.0, TBSP to 25.0, CUP to 160.0, LADLE to 120.0)),
        FoodData("arroz_integral", "Arroz integral", listOf("arroz integral"),
            124.0, 25.8, 2.7, 2.6, 1.0, 68, 62, GRAIN_STARCH, PORTION,
            mapOf(PORTION to 150.0, TBSP to 25.0, CUP to 160.0)),
        FoodData("macarrao", "Macarrão", listOf("macarrao", "espaguete", "massa", "penne", "talharim", "miojo"),
            158.0, 30.9, 1.8, 5.8, 0.9, 49, 40, GRAIN_STARCH, PORTION,
            mapOf(PORTION to 180.0, CUP to 140.0, PIECE to 180.0)),
        FoodData("aveia", "Aveia em flocos", listOf("aveia", "aveia em flocos", "farelo de aveia", "mingau de aveia"),
            394.0, 66.6, 9.1, 13.9, 8.5, 55, 40, GRAIN_STARCH, TBSP, mapOf(TBSP to 15.0, CUP to 80.0, PORTION to 30.0)),
        FoodData("granola", "Granola", listOf("granola"),
            420.0, 65.0, 7.0, 9.0, 13.0, 56, 46, GRAIN_STARCH, PORTION, mapOf(TBSP to 12.0, CUP to 100.0, PORTION to 40.0)),
        FoodData("cereal", "Cereal matinal", listOf("sucrilhos", "cereal", "cereal matinal", "corn flakes", "flocos de milho"),
            380.0, 84.0, 3.0, 7.0, 1.0, 81, 75, GRAIN_STARCH, PORTION, mapOf(CUP to 30.0, PORTION to 30.0)),
        FoodData("farofa", "Farofa", listOf("farofa", "farinha de mandioca"),
            406.0, 80.3, 7.8, 2.1, 9.1, 70, 70, GRAIN_STARCH, TBSP, mapOf(TBSP to 15.0, PORTION to 40.0),
            estimated = true),

        // ---------- Tubérculos ----------
        FoodData("batata", "Batata inglesa cozida", listOf("batata", "batata cozida", "batata inglesa", "pure de batata", "pure"),
            52.0, 11.9, 1.3, 1.2, 0.0, 78, 121, TUBER, UNIT, mapOf(UNIT to 120.0, PORTION to 150.0, TBSP to 30.0)),
        FoodData("batata_doce", "Batata-doce cozida", listOf("batata doce", "batata-doce"),
            77.0, 18.4, 2.2, 0.6, 0.1, 63, 70, TUBER, UNIT, mapOf(UNIT to 130.0, PORTION to 150.0, PIECE to 70.0),
            estimated = true),
        FoodData("batata_frita", "Batata frita", listOf("batata frita", "batatas fritas", "fritas"),
            267.0, 35.6, 8.1, 5.0, 13.1, 64, 74, TUBER, PORTION, mapOf(PORTION to 100.0)),
        FoodData("mandioca", "Mandioca cozida", listOf("mandioca", "aipim", "macaxeira"),
            125.0, 30.1, 1.6, 0.6, 0.3, 70, 80, TUBER, PORTION, mapOf(PORTION to 150.0, PIECE to 80.0),
            estimated = true),

        // ---------- Leguminosas ----------
        FoodData("feijao", "Feijão carioca", listOf("feijao", "feijao carioca", "caldo de feijao"),
            76.0, 13.6, 8.5, 4.8, 0.5, 30, 55, LEGUME, LADLE, mapOf(LADLE to 100.0, PORTION to 100.0, TBSP to 20.0)),
        FoodData("feijao_preto", "Feijão preto", listOf("feijao preto"),
            77.0, 14.0, 8.4, 4.5, 0.5, 30, 55, LEGUME, LADLE, mapOf(LADLE to 100.0, PORTION to 100.0, TBSP to 20.0)),
        FoodData("feijoada", "Feijoada", listOf("feijoada"),
            117.0, 11.6, 5.1, 8.7, 6.5, 40, 55, LEGUME, LADLE, mapOf(LADLE to 150.0, PORTION to 300.0),
            estimated = true),
        FoodData("lentilha", "Lentilha cozida", listOf("lentilha", "grao de bico"),
            93.0, 16.3, 7.9, 6.3, 0.5, 32, 58, LEGUME, LADLE, mapOf(LADLE to 100.0, PORTION to 100.0, TBSP to 20.0)),

        // ---------- Laticínios ----------
        FoodData("leite", "Leite integral", listOf("leite", "leite integral", "copo de leite"),
            61.0, 4.7, 0.0, 3.2, 3.3, 39, 90, DAIRY, GLASS, mapOf(GLASS to 200.0, CUP to 240.0)),
        FoodData("leite_desnatado", "Leite desnatado", listOf("leite desnatado", "leite semidesnatado"),
            35.0, 4.9, 0.0, 3.4, 0.2, 32, 90, DAIRY, GLASS, mapOf(GLASS to 200.0, CUP to 240.0)),
        FoodData("iogurte", "Iogurte natural", listOf("iogurte", "iogurte natural", "coalhada"),
            51.0, 1.9, 0.0, 4.1, 3.0, 35, 115, DAIRY, UNIT, mapOf(UNIT to 170.0, CUP to 200.0)),
        FoodData("iogurte_grego", "Iogurte grego", listOf("iogurte grego", "grego"),
            97.0, 3.9, 0.0, 9.0, 5.0, 35, 100, DAIRY, UNIT, mapOf(UNIT to 100.0), estimated = true),
        FoodData("mucarela", "Queijo muçarela", listOf("queijo", "mucarela", "mussarela", "muzarela", "queijo mucarela", "queijo mussarela", "queijo prato"),
            330.0, 3.0, 0.0, 22.6, 25.2, 0, 45, DAIRY, SLICE, mapOf(SLICE to 15.0, PORTION to 30.0)),
        FoodData("minas", "Queijo minas frescal", listOf("queijo minas", "minas frescal", "queijo branco", "queijo fresco", "ricota"),
            264.0, 3.2, 0.0, 17.4, 20.2, 0, 45, DAIRY, SLICE, mapOf(SLICE to 30.0, PORTION to 30.0)),
        FoodData("coalho", "Queijo coalho", listOf("queijo coalho", "queijo de coalho"),
            300.0, 2.6, 0.0, 22.0, 22.0, 0, 45, DAIRY, UNIT, mapOf(UNIT to 40.0, PIECE to 40.0, SLICE to 30.0)),
        FoodData("requeijao", "Requeijão", listOf("requeijao", "cream cheese"),
            257.0, 2.4, 0.0, 9.6, 23.4, 0, 45, DAIRY, TBSP, mapOf(TBSP to 30.0, TSP to 10.0)),
        FoodData("manteiga", "Manteiga", listOf("manteiga", "margarina"),
            726.0, 0.0, 0.0, 0.4, 82.4, 0, 3, FAT_OIL, TSP, mapOf(TSP to 5.0, TBSP to 10.0, PORTION to 10.0),
            containsDairy = true),
        FoodData("whey", "Whey protein", listOf("whey", "whey protein", "proteina em po"),
            400.0, 8.0, 0.0, 78.0, 6.0, 30, 110, DAIRY, SCOOP, mapOf(SCOOP to 30.0, TBSP to 15.0),
            estimated = true),

        // ---------- Carnes, peixes e ovos ----------
        FoodData("ovo", "Ovo cozido", listOf("ovo", "ovo cozido", "ovo pochê", "ovo poche"),
            146.0, 0.6, 0.0, 13.3, 9.5, 0, 31, EGG, UNIT, mapOf(UNIT to 50.0)),
        FoodData("ovo_frito", "Ovo frito / mexido", listOf("ovo frito", "ovo mexido", "omelete", "omelet"),
            240.0, 1.2, 0.0, 15.6, 18.6, 0, 31, EGG, UNIT, mapOf(UNIT to 50.0, PORTION to 100.0)),
        FoodData("frango", "Peito de frango grelhado", listOf("frango", "peito de frango", "frango grelhado", "file de frango", "sobrecoxa", "coxa de frango"),
            159.0, 0.0, 0.0, 32.0, 2.5, 0, 45, MEAT, FILLET, mapOf(FILLET to 120.0, PORTION to 120.0, PIECE to 100.0, UNIT to 120.0),
            estimated = true),
        FoodData("carne", "Carne bovina grelhada", listOf("carne", "bife", "patinho", "alcatra", "contrafile", "carne moida", "file mignon", "carne bovina", "maminha"),
            219.0, 0.0, 0.0, 35.9, 7.3, 0, 51, MEAT, FILLET, mapOf(FILLET to 120.0, PORTION to 120.0, PIECE to 100.0, TBSP to 25.0, UNIT to 120.0)),
        FoodData("picanha", "Picanha", listOf("picanha", "costela", "churrasco"),
            289.0, 0.0, 0.0, 26.4, 20.3, 0, 51, MEAT, PORTION, mapOf(PORTION to 150.0, FILLET to 150.0, PIECE to 80.0, SLICE to 60.0)),
        FoodData("porco", "Lombo de porco", listOf("porco", "lombo", "bisteca", "carne de porco", "pernil"),
            210.0, 0.0, 0.0, 32.0, 8.0, 0, 51, MEAT, FILLET, mapOf(FILLET to 120.0, PORTION to 120.0, PIECE to 100.0)),
        FoodData("linguica", "Linguiça", listOf("linguica", "salsicha", "calabresa"),
            296.0, 1.0, 0.0, 16.0, 25.0, 0, 45, MEAT, UNIT, mapOf(UNIT to 60.0, PIECE to 60.0)),
        FoodData("bacon", "Bacon", listOf("bacon", "toucinho"),
            500.0, 1.0, 0.0, 30.0, 42.0, 0, 40, MEAT, SLICE, mapOf(SLICE to 10.0, PORTION to 30.0)),
        FoodData("presunto", "Presunto", listOf("presunto", "peito de peru", "blanquet"),
            94.0, 2.0, 0.0, 14.3, 2.7, 0, 50, MEAT, SLICE, mapOf(SLICE to 15.0)),
        FoodData("tilapia", "Peixe grelhado (tilápia)", listOf("peixe", "tilapia", "merluza", "pescada", "file de peixe"),
            128.0, 0.0, 0.0, 26.0, 2.7, 0, 59, FISH, FILLET, mapOf(FILLET to 120.0, PORTION to 120.0)),
        FoodData("salmao", "Salmão", listOf("salmao", "sashimi"),
            208.0, 0.0, 0.0, 20.0, 13.0, 0, 59, FISH, FILLET, mapOf(FILLET to 120.0, PORTION to 120.0, SLICE to 15.0)),
        FoodData("atum", "Atum em conserva", listOf("atum", "sardinha"),
            166.0, 0.0, 0.0, 26.0, 6.0, 0, 59, FISH, CAN, mapOf(CAN to 120.0, UNIT to 120.0, TBSP to 20.0, PORTION to 100.0)),

        // ---------- Frutas ----------
        FoodData("banana", "Banana", listOf("banana", "banana prata", "banana nanica"),
            98.0, 26.0, 2.0, 1.3, 0.1, 51, 81, FRUIT, UNIT, mapOf(UNIT to 70.0)),
        FoodData("maca", "Maçã", listOf("maca", "pera"),
            56.0, 15.2, 1.3, 0.3, 0.0, 36, 59, FRUIT, UNIT, mapOf(UNIT to 130.0)),
        FoodData("laranja", "Laranja", listOf("laranja", "tangerina", "mexerica", "bergamota"),
            37.0, 8.9, 0.8, 1.0, 0.1, 43, 60, FRUIT, UNIT, mapOf(UNIT to 140.0)),
        FoodData("mamao", "Mamão papaia", listOf("mamao", "papaia", "mamao papaia"),
            40.0, 10.4, 1.0, 0.5, 0.1, 59, 60, FRUIT, SLICE, mapOf(SLICE to 150.0, UNIT to 300.0, PORTION to 150.0), estimated = true),
        FoodData("uva", "Uva", listOf("uva", "cacho de uva"),
            53.0, 13.6, 0.9, 0.7, 0.2, 59, 82, FRUIT, PORTION, mapOf(PORTION to 100.0, CUP to 100.0, UNIT to 5.0)),
        FoodData("morango", "Morango", listOf("morango", "frutas vermelhas", "mirtilo"),
            30.0, 6.8, 1.7, 0.9, 0.3, 40, 40, FRUIT, PORTION, mapOf(PORTION to 100.0, CUP to 140.0, UNIT to 12.0), estimated = true),
        FoodData("abacate", "Abacate", listOf("abacate", "guacamole"),
            96.0, 6.0, 6.3, 1.2, 8.4, 15, 20, FRUIT, TBSP, mapOf(TBSP to 30.0, PORTION to 100.0, UNIT to 300.0), estimated = true),
        FoodData("acai", "Açaí na tigela", listOf("acai", "acai na tigela", "tigela de acai"),
            110.0, 21.0, 2.6, 1.5, 3.5, 70, 85, FRUIT, PORTION, mapOf(PORTION to 300.0, CUP to 200.0, UNIT to 300.0), estimated = true),

        // ---------- Vegetais ----------
        FoodData("salada", "Salada de folhas", listOf("salada", "alface", "rucula", "tomate", "pepino", "agriao", "legumes"),
            15.0, 2.9, 1.8, 1.2, 0.2, 15, 15, VEGETABLE, PORTION, mapOf(PORTION to 80.0, CUP to 50.0), estimated = true),
        FoodData("brocolis", "Brócolis cozido", listOf("brocolis", "couve flor", "couve", "abobrinha", "vagem", "cenoura"),
            25.0, 4.4, 3.4, 2.1, 0.5, 15, 20, VEGETABLE, PORTION, mapOf(PORTION to 80.0, CUP to 90.0, TBSP to 20.0), estimated = true),

        // ---------- Gorduras e oleaginosas ----------
        FoodData("azeite", "Azeite de oliva", listOf("azeite", "azeite de oliva", "oleo"),
            884.0, 0.0, 0.0, 0.0, 100.0, 0, 3, FAT_OIL, TBSP, mapOf(TBSP to 13.0, TSP to 4.0), estimated = true),
        FoodData("amendoim", "Amendoim", listOf("amendoim"),
            581.0, 18.7, 8.0, 22.5, 47.0, 14, 20, NUTS, PORTION, mapOf(PORTION to 30.0, TBSP to 15.0, CUP to 140.0)),
        FoodData("castanha", "Castanhas", listOf("castanha", "castanha de caju", "castanha do para", "nozes", "amendoas", "mix de castanhas"),
            570.0, 29.0, 3.7, 18.5, 46.0, 22, 20, NUTS, PORTION, mapOf(PORTION to 30.0, UNIT to 3.0, TBSP to 12.0), estimated = true),
        FoodData("pasta_amendoim", "Pasta de amendoim", listOf("pasta de amendoim", "manteiga de amendoim"),
            590.0, 20.0, 6.0, 25.0, 50.0, 14, 20, NUTS, TBSP, mapOf(TBSP to 15.0, TSP to 5.0), estimated = true),

        // ---------- Doces e lanches ----------
        FoodData("chocolate", "Chocolate ao leite", listOf("chocolate", "chocolate ao leite", "bombom", "barra de chocolate"),
            540.0, 59.6, 2.2, 7.2, 30.3, 43, 100, SWEET, PIECE, mapOf(PIECE to 25.0, UNIT to 25.0, PORTION to 25.0),
            containsDairy = true),
        FoodData("brigadeiro", "Brigadeiro", listOf("brigadeiro", "beijinho"),
            400.0, 61.0, 1.5, 4.0, 15.0, 65, 110, SWEET, UNIT, mapOf(UNIT to 20.0),
            containsDairy = true, estimated = true),
        FoodData("bolo", "Bolo simples", listOf("bolo", "bolo de cenoura", "bolo de fuba", "bolo de chocolate"),
            330.0, 52.0, 0.9, 5.0, 12.0, 65, 82, SWEET, SLICE, mapOf(SLICE to 60.0, PIECE to 60.0)),
        FoodData("biscoito_recheado", "Biscoito recheado", listOf("biscoito recheado", "bolacha recheada", "cookie", "biscoito doce", "bolacha"),
            472.0, 70.5, 3.0, 6.4, 19.6, 65, 92, SWEET, UNIT, mapOf(UNIT to 13.0, PORTION to 30.0)),
        FoodData("cream_cracker", "Biscoito cream cracker", listOf("cream cracker", "biscoito de agua e sal", "agua e sal", "biscoito salgado"),
            432.0, 68.7, 2.5, 10.1, 14.4, 65, 87, BAKERY, UNIT, mapOf(UNIT to 6.0, PORTION to 30.0)),
        FoodData("sorvete", "Sorvete", listOf("sorvete", "picole", "gelato"),
            200.0, 24.0, 0.5, 3.5, 10.0, 51, 89, SWEET, PORTION, mapOf(PORTION to 100.0, UNIT to 60.0, TBSP to 25.0),
            containsDairy = true),
        FoodData("coxinha", "Coxinha / salgado frito", listOf("coxinha", "salgado", "pastel", "kibe", "quibe", "esfiha", "empada", "risole"),
            270.0, 30.0, 1.5, 9.0, 13.0, 70, 75, SNACK, UNIT, mapOf(UNIT to 80.0), estimated = true),
        FoodData("pizza", "Pizza de muçarela", listOf("pizza", "pizza de mucarela", "pizza de calabresa"),
            270.0, 30.0, 1.6, 11.0, 11.5, 60, 70, SNACK, SLICE, mapOf(SLICE to 100.0, PIECE to 100.0),
            containsDairy = true, estimated = true),
        FoodData("hamburguer", "Hambúrguer (sanduíche)", listOf("hamburguer", "x burguer", "x-burguer", "x salada", "cheeseburger", "sanduiche", "misto quente", "lanche"),
            250.0, 25.0, 1.5, 13.0, 11.0, 66, 75, SNACK, UNIT, mapOf(UNIT to 200.0), containsDairy = true, estimated = true),

        // ---------- Bebidas ----------
        FoodData("cafe", "Café sem açúcar", listOf("cafe", "cafe sem acucar", "cafe preto", "cafezinho", "expresso", "espresso", "cafe puro", "cafe com adocante"),
            2.0, 0.3, 0.0, 0.1, 0.0, 0, 0, BEVERAGE, CUP, mapOf(CUP to 50.0, UNIT to 50.0, GLASS to 200.0)),
        FoodData("cafe_acucar", "Café com açúcar", listOf("cafe com acucar", "cafe adocado", "cafezinho com acucar"),
            80.0, 20.0, 0.0, 0.1, 0.0, 65, 80, SUGARY_DRINK, CUP, mapOf(CUP to 50.0, UNIT to 50.0, GLASS to 200.0), estimated = true),
        FoodData("cafe_leite", "Café com leite", listOf("cafe com leite", "pingado", "cappuccino", "capuccino", "latte"),
            32.0, 2.5, 0.0, 1.7, 1.7, 39, 90, DAIRY, CUP, mapOf(CUP to 200.0, UNIT to 200.0, GLASS to 200.0), estimated = true),
        FoodData("cha", "Chá sem açúcar", listOf("cha", "cha verde", "cha sem acucar", "cha mate", "cha preto", "cha de camomila", "chimarrao", "agua", "agua com gas", "refrigerante zero", "refri zero", "coca zero"),
            1.0, 0.2, 0.0, 0.0, 0.0, 0, 0, BEVERAGE, CUP, mapOf(CUP to 200.0, UNIT to 200.0, GLASS to 250.0, CAN to 350.0)),
        FoodData("acucar", "Açúcar", listOf("acucar", "acucar refinado", "acucar mascavo"),
            387.0, 99.5, 0.0, 0.0, 0.0, 65, 80, SWEET, TSP, mapOf(TSP to 5.0, TBSP to 12.0), estimated = true),
        FoodData("mel", "Mel", listOf("mel"),
            309.0, 84.0, 0.3, 0.0, 0.0, 61, 80, SWEET, TBSP, mapOf(TBSP to 20.0, TSP to 7.0), estimated = true),
        FoodData("refrigerante", "Refrigerante", listOf("refrigerante", "refri", "coca", "coca cola", "guarana", "soda", "fanta"),
            39.0, 10.0, 0.0, 0.0, 0.0, 63, 75, SUGARY_DRINK, CAN, mapOf(CAN to 350.0, GLASS to 250.0, UNIT to 350.0), estimated = true),
        FoodData("suco_laranja", "Suco de laranja", listOf("suco", "suco de laranja", "suco natural", "suco de fruta"),
            45.0, 10.4, 0.2, 0.7, 0.1, 50, 60, SUGARY_DRINK, GLASS, mapOf(GLASS to 250.0, CUP to 240.0, UNIT to 250.0), estimated = true),
        FoodData("cerveja", "Cerveja", listOf("cerveja", "chopp", "chope", "breja"),
            41.0, 3.3, 0.0, 0.3, 0.0, 66, 45, BEVERAGE, CAN, mapOf(CAN to 350.0, GLASS to 300.0, UNIT to 350.0), estimated = true),
        FoodData("vinho", "Vinho", listOf("vinho", "vinho tinto", "taca de vinho"),
            85.0, 2.6, 0.0, 0.1, 0.0, 0, 10, BEVERAGE, GLASS, mapOf(GLASS to 150.0, UNIT to 150.0), estimated = true),
        FoodData("agua_coco", "Água de coco", listOf("agua de coco"),
            22.0, 5.3, 0.1, 0.0, 0.0, 54, 50, SUGARY_DRINK, GLASS, mapOf(GLASS to 300.0, UNIT to 300.0), estimated = true),
    )

    fun byId(id: String): FoodData? = foods.firstOrNull { it.id == id }
}
