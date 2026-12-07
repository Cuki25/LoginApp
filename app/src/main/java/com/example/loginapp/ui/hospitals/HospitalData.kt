package com.example.loginapp.ui.hospitals

/**
 * STI College – Global City campus origin point for route calculations
 */
val STI_CAMPUS_ORIGIN = Pair(14.55235, 121.05608)

/**
 * Hospital location data with exact GPS coordinates and driving route waypoints
 */
data class HospitalInfo(
    val name: String,
    val city: String,
    val address: String,
    val contact: String,
    val hours: String,
    val services: List<String>,
    val mapsUrl: String,
    val latitude: Double,
    val longitude: Double,
    val routeWaypoints: List<Pair<Double, Double>>,
    val distance: String,
    val estimatedTime: String,
    val primaryRouteName: String,
    val directionUrl: String
)

/**
 * Complete hospital directory with accurate GPS coordinates and road waypoints
 * tracing the primary driving route from STI College Global City
 */
val hospitalsWithCoordinates = listOf(
    HospitalInfo(
        name = "St. Luke's Medical Center — Global City",
        city = "Taguig City",
        address = "5th Ave corner 32nd Street, Bonifacio Global City, Taguig",
        contact = "(02) 8789 7700",
        hours = "Open 24/7",
        services = listOf("Emergency room", "Trauma care", "Intensive care", "Laboratory"),
        mapsUrl = "https://maps.app.goo.gl/T9JuaXzySAs9xCZd6",
        latitude = 14.5553,
        longitude = 121.0478,
        routeWaypoints = listOf(
            Pair(14.55235, 121.05608), // STI Campus
            Pair(14.5536, 121.0545),   // University Pkwy
            Pair(14.5551, 121.0512),   // 32nd & 9th
            Pair(14.5553, 121.0478)    // St Luke's
        ),
        distance = "1.1 km",
        estimatedTime = "4–6 mins drive (~13 mins walk)",
        primaryRouteName = "via University Pkwy & 32nd Street",
        directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/St.+Luke's+Medical+Center+-+BGC,+5th+Ave,+Taguig,+1634+Metro+Manila/@14.5539764,121.0496675,17z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8f6d97d4a9b:0x185dbfb0e8c281cd!2m2!1d121.0482642!2d14.5550704?entry=ttu"
    ),
    HospitalInfo(
        name = "Medical Center of Taguig City, Inc.",
        city = "Taguig City",
        address = "Pedro Cayetano Boulevard, Ususan, Taguig",
        contact = "(02) 8888 6284",
        hours = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Laboratory", "Pharmacy"),
        mapsUrl = "https://maps.app.goo.gl/LhbxPF34JDoVrq8d9",
        latitude = 14.5284,
        longitude = 121.0695,
        routeWaypoints = listOf(
            Pair(14.55235, 121.05608), // STI Campus
            Pair(14.5450, 121.0575),   // C-5 Southbound
            Pair(14.5335, 121.0628),   // C-5 & Levi Mariano Ave
            Pair(14.5284, 121.0695)    // Medical Center Taguig
        ),
        distance = "3.4 km",
        estimatedTime = "10–14 mins drive",
        primaryRouteName = "via C-5 Road Southbound",
        directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Medical+Center+of+Taguig+City,+Inc.,+Pedro+Cayetano+Boulevard,+Taguig,+1630+Metro+Manila/@14.5397575,121.0527442,15.5z/data=!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8bbbca9cbf7:0xf5b24ae818c532d8!2m2!1d121.0653207!2d14.5308767?entry=ttu"
    ),
    HospitalInfo(
        name = "Makati Life Medical Center",
        city = "Makati City",
        address = "Metropolitan Avenue corner Malugay St, Makati",
        contact = "(02) 8888 2020",
        hours = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Imaging", "Pharmacy"),
        mapsUrl = "https://maps.app.goo.gl/s3fUa3TZk4tE84Mw7",
        latitude = 14.5608,
        longitude = 121.0145,
        routeWaypoints = listOf(
            Pair(14.55235, 121.05608), // STI Campus
            Pair(14.5588, 121.0462),   // Kalayaan Ave
            Pair(14.5612, 121.0285),   // Gil Puyat Ave
            Pair(14.5608, 121.0145)    // Makati Life
        ),
        distance = "5.2 km",
        estimatedTime = "15–22 mins drive",
        primaryRouteName = "via Kalayaan Ave & Sen. Gil Puyat Ave",
        directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Makati+Life+Medical+Center,+Metropolitan+Avenue+and,+Malugay,+Makati+City,+1209+Metro+Manila/@14.5541981,121.0312569,15z/data=!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c9a72735b741:0x5f8de0844b334e94!2m2!1d121.0174936!2d14.5634889?entry=ttu"
    ),
    HospitalInfo(
        name = "Allied Care Experts (ACE) Medical Center — Pateros",
        city = "Pateros",
        address = "884 P. Herrera Street, Brgy. Aguho, Pateros",
        contact = "(02) 8706 9395",
        hours = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Laboratory"),
        mapsUrl = "https://maps.app.goo.gl/MtaVP7swfeZKRNLx5",
        latitude = 14.5457,
        longitude = 121.0664,
        routeWaypoints = listOf(
            Pair(14.55235, 121.05608), // STI Campus
            Pair(14.5485, 121.0608),   // C-5 & M. Almeda St
            Pair(14.5457, 121.0664)    // ACE Pateros
        ),
        distance = "2.1 km",
        estimatedTime = "7–10 mins drive",
        primaryRouteName = "via C-5 & M. Almeda St",
        directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Allied+Care+Experts+(ACE)+Medical+Center+-+Pateros,+884+P.+Herrera,+St,+Pateros,+Metro+Manila/@14.5492874,121.0567957,16z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8911d56dea9:0x73d9b095c0210c40!2m2!1d121.0652003!2d14.5440787?entry=ttu"
    ),
    HospitalInfo(
        name = "Ospital ng Makati",
        city = "Makati City",
        address = "Sampaguita St corner Apitong St, Pembo, Makati",
        contact = "(02) 8882 6316",
        hours = "Open 24/7",
        services = listOf("Emergency room", "Outpatient care", "Maternity", "Pharmacy"),
        mapsUrl = "https://maps.app.goo.gl/WXVoojgWi3ZgZgRF8",
        latitude = 14.5468,
        longitude = 121.0619,
        routeWaypoints = listOf(
            Pair(14.55235, 121.05608), // STI Campus
            Pair(14.5492, 121.0592),   // University Pkwy & Sampaguita St, Pembo
            Pair(14.5468, 121.0619)    // Ospital ng Makati
        ),
        distance = "1.5 km",
        estimatedTime = "5–8 mins drive",
        primaryRouteName = "via University Pkwy & Sampaguita St, Pembo",
        directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Ospital+ng+Makati,+Sampaguita+St,+Taguig,+1218+Metro+Manila/@14.546835,121.0527991,16z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c8948318d7fd:0x9eccc6180e550315!2m2!1d121.0617567!2d14.5465072?entry=ttu"
    ),
    HospitalInfo(
        name = "Rizal Medical Center",
        city = "Pasig City",
        address = "Pasig Blvd, Pasig City",
        contact = "(02) 8865 8400",
        hours = "Open 24/7",
        services = listOf("Emergency room", "Trauma care", "Outpatient care", "Laboratory"),
        mapsUrl = "https://maps.app.goo.gl/vtZteTpuCHY2efeAA",
        latitude = 14.5645,
        longitude = 121.0659,
        routeWaypoints = listOf(
            Pair(14.55235, 121.05608), // STI Campus
            Pair(14.5595, 121.0615),   // C-5 Northbound & Pasig Blvd
            Pair(14.5645, 121.0659)    // Rizal Medical Center
        ),
        distance = "3.2 km",
        estimatedTime = "10–15 mins drive",
        primaryRouteName = "via C-5 Road Northbound",
        directionUrl = "https://www.google.com/maps/dir/STI+College+-+Global+City,+STI+Academic+Center,+University+Pkwy,+Taguig,+Metro+Manila/Rizal+Medical+Center,+Pasig+Blvd,+Pasig,+1600+Metro+Manila/@14.55969,121.0506866,15z/data=!3m1!4b1!4m13!4m12!1m5!1m1!1s0x3397c8f34dcf2a31:0xb94e4975d83d70f5!2m2!1d121.0560769!2d14.55235!1m5!1m1!1s0x3397c864ef31dd67:0x4a6a4e6897fd2ebf!2m2!1d121.0660398!2d14.5632873?entry=ttu"
    )
)
