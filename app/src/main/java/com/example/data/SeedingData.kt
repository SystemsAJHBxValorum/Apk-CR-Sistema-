package com.example.data

object SeedingData {
    val PRELOADED_PRODUCTS = listOf(
        // === BEBIDAS: GASEOSAS (15) ===
        Product(name = "Coca-Cola Original 600ml", brand = "Coca-Cola", category = "Gaseosas", type = "SUPER", price = 1200.0, stock = 45, unitType = "unidad"),
        Product(name = "Coca-Cola Zero 600ml", brand = "Coca-Cola", category = "Gaseosas", type = "SUPER", price = 1200.0, stock = 30, unitType = "unidad"),
        Product(name = "Fanta Naranja 600ml", brand = "Fanta", category = "Gaseosas", type = "SUPER", price = 1000.0, stock = 25, unitType = "unidad"),
        Product(name = "Fanta Uva 600ml", brand = "Fanta", category = "Gaseosas", type = "SUPER", price = 1000.0, stock = 20, unitType = "unidad"),
        Product(name = "Sprite 600ml", brand = "Sprite", category = "Gaseosas", type = "SUPER", price = 1100.0, stock = 35, unitType = "unidad"),
        Product(name = "Sprite Zero 600ml", brand = "Sprite", category = "Gaseosas", type = "SUPER", price = 1100.0, stock = 15, unitType = "unidad"),
        Product(name = "Fresca Toronja 600ml", brand = "Fresca", category = "Gaseosas", type = "SUPER", price = 1000.0, stock = 28, unitType = "unidad"),
        Product(name = "Manzana Lift 600ml", brand = "Coca-Cola", category = "Gaseosas", type = "SUPER", price = 1100.0, stock = 10, unitType = "unidad"),
        Product(name = "Canada Dry Ginger Ale", brand = "Canada Dry", category = "Gaseosas", type = "SUPER", price = 1200.0, stock = 24, unitType = "unidad"),
        Product(name = "7 Up 600ml", brand = "7 Up", category = "Gaseosas", type = "SUPER", price = 1000.0, stock = 18, unitType = "unidad"),
        Product(name = "Pepsi 600ml", brand = "Pepsi", category = "Gaseosas", type = "SUPER", price = 1000.0, stock = 40, unitType = "unidad"),
        Product(name = "Mirinda Naranja", brand = "Mirinda", category = "Gaseosas", type = "SUPER", price = 950.0, stock = 15, unitType = "unidad"),
        Product(name = "Crush Naranja", brand = "Crush", category = "Gaseosas", type = "SUPER", price = 950.0, stock = 12, unitType = "unidad"),
        Product(name = "Cola Carta Roja", brand = "Cola Carta", category = "Gaseosas", type = "SUPER", price = 850.0, stock = 30, unitType = "unidad"),
        Product(name = "Tropical Té Melocotón 500ml", brand = "Tropical", category = "Gaseosas", type = "SUPER", price = 1000.0, stock = 50, unitType = "unidad"),
        Product(name = "Cerveza Cristal Sin Alcohol", brand = "Cristal", category = "Gaseosas", type = "SUPER", price = 900.0, stock = 20, unitType = "unidad"),

        // === BEBIDAS: AGUAS Y NÉCTARES (12) ===
        Product(name = "Néctar del Valle Manzana 330ml", brand = "Del Valle", category = "Aguas y Néctares", type = "SUPER", price = 800.0, stock = 25, unitType = "unidad"),
        Product(name = "Jugo Jumex Melocotón 335ml", brand = "Jumex", category = "Aguas y Néctares", type = "SUPER", price = 850.0, stock = 30, unitType = "unidad"),
        Product(name = "Agua Cristal Sin Gas 600ml", brand = "Cristal", category = "Aguas y Néctares", type = "SUPER", price = 650.0, stock = 60, unitType = "unidad"),
        Product(name = "Agua San Carlos Botella 1L", brand = "San Carlos", category = "Aguas y Néctares", type = "SUPER", price = 800.0, stock = 40, unitType = "unidad"),
        Product(name = "Grapette Uva 355ml", brand = "Grapette", category = "Aguas y Néctares", type = "SUPER", price = 750.0, stock = 15, unitType = "unidad"),
        Product(name = "Agua Mineral Peñafiel Limón", brand = "Peñafiel", category = "Aguas y Néctares", type = "SUPER", price = 1000.0, stock = 18, unitType = "unidad"),
        Product(name = "Agua Mineral Salas 600ml", brand = "Salas", category = "Aguas y Néctares", type = "SUPER", price = 700.0, stock = 20, unitType = "unidad"),
        Product(name = "Agua Dulce Tradicional 1L", brand = "Florida", category = "Aguas y Néctares", type = "SUPER", price = 1200.0, stock = 15, unitType = "unidad"),
        Product(name = "Agua Cristal con Gas 600ml", brand = "Cristal", category = "Aguas y Néctares", type = "SUPER", price = 700.0, stock = 30, unitType = "unidad"),
        Product(name = "Tapita Naranja 250ml", brand = "Tapita", category = "Aguas y Néctares", type = "SUPER", price = 450.0, stock = 35, unitType = "unidad"),
        Product(name = "Naranja Citric 1L", brand = "Citric", category = "Aguas y Néctares", type = "SUPER", price = 2100.0, stock = 12, unitType = "unidad"),
        Product(name = "Néctar Florida Naranja 1L", brand = "Florida", category = "Aguas y Néctares", type = "SUPER", price = 1400.0, stock = 18, unitType = "unidad"),

        // === BEBIDAS: ENERGIZANTES Y DEPORTIVAS (7) ===
        Product(name = "Red Bull 250ml", brand = "Red Bull", category = "Energizantes", type = "SUPER", price = 1800.0, stock = 25, unitType = "unidad"),
        Product(name = "Monster Energy 473ml", brand = "Monster", category = "Energizantes", type = "SUPER", price = 1750.0, stock = 30, unitType = "unidad"),
        Product(name = "Gatorade Blue Bolt 600ml", brand = "Gatorade", category = "Deportivas", type = "SUPER", price = 1200.0, stock = 40, unitType = "unidad"),
        Product(name = "Powerade Frutas Tropicales 1L", brand = "Powerade", category = "Deportivas", type = "SUPER", price = 1500.0, stock = 25, unitType = "unidad"),
        Product(name = "Pep SPEED Energizante", brand = "Speed", category = "Energizantes", type = "SUPER", price = 1100.0, stock = 15, unitType = "unidad"),
        Product(name = "Rockstar Energy Drink", brand = "Rockstar", category = "Energizantes", type = "SUPER", price = 1400.0, stock = 20, unitType = "unidad"),
        Product(name = "Burn Energy Blueberry", brand = "Burn", category = "Energizantes", type = "SUPER", price = 1300.0, stock = 10, unitType = "unidad"),

        // === BEBIDAS: SOYA Y LECHES (7) ===
        Product(name = "Leche Dos Pinos Semidescremada 1L", brand = "Dos Pinos", category = "Lácteos y Leches", type = "SUPER", price = 950.0, stock = 50, unitType = "unidad"),
        Product(name = "Leche Entera Dos Pinos 1L", brand = "Dos Pinos", category = "Lácteos y Leches", type = "SUPER", price = 950.0, stock = 45, unitType = "unidad"),
        Product(name = "Leche Pinito 350g (Polvo)", brand = "Dos Pinos", category = "Lácteos y Leches", type = "SUPER", price = 2300.0, stock = 20, unitType = "unidad"),
        Product(name = "Soya Vida Original 1L", brand = "Soya Vida", category = "Leches Soya", type = "SUPER", price = 1300.0, stock = 15, unitType = "unidad"),
        Product(name = "V-Soy Soya Multi-Grain", brand = "V-Soy", category = "Leches Soya", type = "SUPER", price = 1600.0, stock = 10, unitType = "unidad"),
        Product(name = "Leche Nido Fortificada 800g", brand = "Nido", category = "Lácteos y Leches", type = "SUPER", price = 5200.0, stock = 12, unitType = "unidad"),
        Product(name = "Leche Condensada Dos Pinos", brand = "Dos Pinos", category = "Lácteos y Leches", type = "SUPER", price = 1100.0, stock = 25, unitType = "unidad"),

        // === BEBIDAS: CAFÉ Y TÉ (5) ===
        Product(name = "Café 1820 Clásico Molido 250g", brand = "1820", category = "Café y Té", type = "SUPER", price = 1850.0, stock = 30, unitType = "unidad"),
        Product(name = "Café Britt Expreso Gourmet 340g", brand = "Britt", category = "Café y Té", type = "SUPER", price = 4800.0, stock = 15, unitType = "unidad"),
        Product(name = "Café Rey Tarrazú Gourmet 250g", brand = "Rey", category = "Café y Té", type = "SUPER", price = 1950.0, stock = 22, unitType = "unidad"),
        Product(name = "Té Helado Lipton Limón 500ml", brand = "Lipton", category = "Café y Té", type = "SUPER", price = 950.0, stock = 35, unitType = "unidad"),
        Product(name = "Té Nestea de Limón 450g Polvo", brand = "Nestea", category = "Café y Té", type = "SUPER", price = 2200.0, stock = 18, unitType = "unidad"),

        // === BEBIDAS ALCOHÓLICAS (10) ===
        Product(name = "Cerveza Imperial Lata 350ml", brand = "Imperial", category = "Alcohólicas", type = "SUPER", price = 1100.0, stock = 120, unitType = "unidad"),
        Product(name = "Cerveza Pilsen Lata 350ml", brand = "Pilsen", category = "Alcohólicas", type = "SUPER", price = 1100.0, stock = 100, unitType = "unidad"),
        Product(name = "Cerveza Bavaria Gold Lata 350ml", brand = "Bavaria", category = "Alcohólicas", type = "SUPER", price = 1300.0, stock = 50, unitType = "unidad"),
        Product(name = "Cerveza Rock Ice Lata 350ml", brand = "Rock Ice", category = "Alcohólicas", type = "SUPER", price = 1150.0, stock = 60, unitType = "unidad"),
        Product(name = "Cerveza Heineken Lata 350ml", brand = "Heineken", category = "Alcohólicas", type = "SUPER", price = 1400.0, stock = 80, unitType = "unidad"),
        Product(name = "Cerveza Corona Botella 355ml", brand = "Corona", category = "Alcohólicas", type = "SUPER", price = 1500.0, stock = 75, unitType = "unidad"),
        Product(name = "Ron Centenario Añejo 7 Años 750ml", brand = "Centenario", category = "Alcohólicas", type = "SUPER", price = 11500.0, stock = 15, unitType = "unidad"),
        Product(name = "Ron Flor de Caña 4 Años 750ml", brand = "Flor de Caña", category = "Alcohólicas", type = "SUPER", price = 9500.0, stock = 12, unitType = "unidad"),
        Product(name = "Vodka Smirnoff Red 750ml", brand = "Smirnoff", category = "Alcohólicas", type = "SUPER", price = 8900.0, stock = 14, unitType = "unidad"),
        Product(name = "Whisky Johnnie Walker Red Label 750ml", brand = "Johnnie Walker", category = "Alcohólicas", type = "SUPER", price = 14500.0, stock = 10, unitType = "unidad"),

        // === ALIMENTOS: PANADERÍA Y GALLETAS ===
        Product(name = "Pan de Molde Blanco Bimbo", brand = "Bimbo", category = "Panadería", type = "SUPER", price = 1700.0, stock = 20, unitType = "unidad"),
        Product(name = "Galletas Chiky Chocolate Pozuelo (6 pack)", brand = "Pozuelo", category = "Galletas", type = "SUPER", price = 1100.0, stock = 30, unitType = "unidad"),
        Product(name = "Galletas Club Social Pozuelo x24", brand = "Pozuelo", category = "Galletas", type = "SUPER", price = 2400.0, stock = 15, unitType = "caja"),
        Product(name = "Galletas Saltín Noel Tradicional", brand = "Noel", category = "Galletas", type = "SUPER", price = 1200.0, stock = 25, unitType = "unidad"),
        Product(name = "Galletas Sándwich Vainilla Pozuelo", brand = "Pozuelo", category = "Galletas", type = "SUPER", price = 1050.0, stock = 20, unitType = "unidad"),

        // === ALIMENTOS: CHOCOLATES Y DULCES ===
        Product(name = "Chocolates Tapita Pozuelo", brand = "Pozuelo", category = "Dulces", type = "SUPER", price = 250.0, stock = 100, unitType = "unidad"),
        Product(name = "Bon Bon Bum Fresas (Bolsa x24)", brand = "Arcor", category = "Dulces", type = "SUPER", price = 1950.0, stock = 15, unitType = "paquete"),
        Product(name = "Chocolate Jet Tradicional 12g", brand = "Jet", category = "Dulces", type = "SUPER", price = 200.0, stock = 150, unitType = "unidad"),
        Product(name = "Chocolate Snickers Barra 45g", brand = "Snickers", category = "Dulces", type = "SUPER", price = 850.0, stock = 40, unitType = "unidad"),

        // === ALIMENTOS: LÁCTEOS Y DERIVADOS ===
        Product(name = "Queso Turrialba Dos Pinos 400g", brand = "Dos Pinos", category = "Lácteos", type = "SUPER", price = 2400.0, stock = 18, unitType = "unidad"),
        Product(name = "Mantequilla Dos Pinos con Sal 115g", brand = "Dos Pinos", category = "Lácteos", type = "SUPER", price = 850.0, stock = 30, unitType = "unidad"),
        Product(name = "Yogur Griego Dos Pinos Frutos Rojos", brand = "Dos Pinos", category = "Lácteos", type = "SUPER", price = 1100.0, stock = 20, unitType = "unidad"),

        // === ALIMENTOS: GRANOS Y ABARROTES ===
        Product(name = "Arroz Tío Pepe de Costa Rica 1.8kg", brand = "Tío Pepe", category = "Granos", type = "SUPER", price = 1650.0, stock = 40, unitType = "unidad"),
        Product(name = "Frijoles Negros Molidos Don Pedro 400g", brand = "Don Pedro", category = "Granos", type = "SUPER", price = 950.0, stock = 35, unitType = "unidad"),
        Product(name = "Pastas La Garza Espagueti 250g", brand = "La Garza", category = "Abarrotes", type = "SUPER", price = 450.0, stock = 50, unitType = "unidad"),
        Product(name = "Aceite de Cocina Crisol 900ml", brand = "Crisol", category = "Abarrotes", type = "SUPER", price = 1900.0, stock = 25, unitType = "unidad"),

        // === PRODUCTOS DE LIMPIEZA ===
        Product(name = "Papel Higiénico Elite Ultra-Doble 4 rollos", brand = "Elite", category = "Hogar", type = "SUPER", price = 1350.0, stock = 30, unitType = "unidad"),
        Product(name = "Detergente Ariel Power Líquido 1L", brand = "Ariel", category = "Limpieza", type = "SUPER", price = 2950.0, stock = 15, unitType = "unidad"),
        Product(name = "Jabón en Barra Lirio Suave", brand = "Lirio", category = "Limpieza", type = "SUPER", price = 650.0, stock = 40, unitType = "unidad")
    )

    val PRELOADED_BAR_ITEMS = listOf(
        // BEBIDA ALCOHÓLICA BAR (BAR_DRINK_ALCOHOL)
        Product(name = "Imperial Fría 350ml", brand = "Imperial", category = "Cervezas", type = "BAR_DRINK_ALCOHOL", price = 1500.0, stock = 90, unitType = "unidad"),
        Product(name = "Pilsen de Vestir 350ml", brand = "Pilsen", category = "Cervezas", type = "BAR_DRINK_ALCOHOL", price = 1500.0, stock = 80, unitType = "unidad"),
        Product(name = "Bavaria Dark Stout", brand = "Bavaria", category = "Cervezas", type = "BAR_DRINK_ALCOHOL", price = 1800.0, stock = 40, unitType = "unidad"),
        Product(name = "Ron Centenario con Coca-Cola (Trago)", brand = "Centenario", category = "Cocteles", type = "BAR_DRINK_ALCOHOL", price = 2500.0, stock = 100, unitType = "unidad"),
        Product(name = "Vodka Tonic Smirnoff", brand = "Smirnoff", category = "Cocteles", type = "BAR_DRINK_ALCOHOL", price = 2800.0, stock = 100, unitType = "unidad"),
        Product(name = "Michelada Imperial Exclusiva", brand = "Imperial", category = "Cocteles", type = "BAR_DRINK_ALCOHOL", price = 2300.0, stock = 100, unitType = "unidad"),

        // BEBIDA SIN ALCOHÓLICA BAR (BAR_DRINK_NO_ALCOHOL)
        Product(name = "Té Frío Tropical Orgánico 500ml", brand = "Tropical", category = "Refrescos", type = "BAR_DRINK_NO_ALCOHOL", price = 1100.0, stock = 50, unitType = "unidad"),
        Product(name = "Coca-Cola Original Helada", brand = "Coca-Cola", category = "Refrescos", type = "BAR_DRINK_NO_ALCOHOL", price = 1200.0, stock = 60, unitType = "unidad"),
        Product(name = "Agua de Soya Helada", brand = "V-Soy", category = "Saludable", type = "BAR_DRINK_NO_ALCOHOL", price = 1500.0, stock = 20, unitType = "unidad"),
        Product(name = "Limonada Natural Imperial", brand = "Casero", category = "Naturales", type = "BAR_DRINK_NO_ALCOHOL", price = 1200.0, stock = 50, unitType = "unidad"),

        // COMIDAS BAR (BAR_FOOD...)
        Product(name = "Chifrijo Crujiente Especial CR", brand = "Cocina", category = "Los más comprados", type = "BAR_FOOD_COMPRADOS", price = 4500.0, stock = 200, unitType = "unidad"),
        Product(name = "Patacones Crujientes con Frijoles y Guacamole", brand = "Cocina", category = "Los más comprados", type = "BAR_FOOD_COMPRADOS", price = 3000.0, stock = 150, unitType = "unidad"),
        Product(name = "Ceviche de Corvina Costarricense", brand = "Cocina", category = "Recomendados de la Casa", type = "BAR_FOOD_RECOMENDADOS", price = 3800.0, stock = 80, unitType = "unidad"),
        Product(name = "Casado Sabor Tico (Res / Pollo)", brand = "Cocina", category = "Recomendados de la Casa", type = "BAR_FOOD_RECOMENDADOS", price = 4000.0, stock = 80, unitType = "unidad"),
        Product(name = "Surtido de Bocas Mixtas Ticas", brand = "Cocina", category = "Resto del Menú", type = "BAR_FOOD_REST", price = 5500.0, stock = 90, unitType = "unidad"),
        Product(name = "Empanada de Carne y Queso", brand = "Cocina", category = "Resto del Menú", type = "BAR_FOOD_REST", price = 1500.0, stock = 100, unitType = "unidad")
    )
}
