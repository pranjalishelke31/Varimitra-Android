package com.example.varimitra.data

import com.example.varimitra.FacilityType

object FacilityRepository {

    fun getFacilitiesForCategory(category: FacilityType): List<Facility> {
        return when (category) {
            FacilityType.WOMEN_SAFETY -> listOf(
                Facility(
                    id = "ws_1",
                    name = "Women Help Desk 1",
                    category = FacilityType.WOMEN_SAFETY,
                    latitude = 17.6765,
                    longitude = 75.9050,
                    address = "Near Main Security Booth, Pandharpur",
                    distance = "200 m",
                    availability = "Open 24 Hours",
                    phone = "1091"
                ),
                Facility(
                    id = "ws_2",
                    name = "Police Mobile Safety Van",
                    category = FacilityType.WOMEN_SAFETY,
                    latitude = 17.6780,
                    longitude = 75.9090,
                    address = "Central Chowk, Pandharpur",
                    distance = "450 m",
                    availability = "Open 24 Hours",
                    phone = "112"
                ),
                Facility(
                    id = "ws_3",
                    name = "Safe Rest Pavilion for Women",
                    category = FacilityType.WOMEN_SAFETY,
                    latitude = 17.6800,
                    longitude = 75.9110,
                    address = "Near Temple Gate 2",
                    distance = "650 m",
                    availability = "Open 6 AM - 10 PM",
                    phone = "1091"
                )
            )

            FacilityType.WATER -> listOf(
                Facility(
                    id = "w_1",
                    name = "Public Water Tap",
                    category = FacilityType.WATER,
                    latitude = 17.6750,
                    longitude = 75.9060,
                    address = "Near Main Road, Pandharpur",
                    distance = "200 m",
                    availability = "Open 24 Hours"
                ),
                Facility(
                    id = "w_2",
                    name = "Community Water Center",
                    category = FacilityType.WATER,
                    latitude = 17.6780,
                    longitude = 75.9100,
                    address = "Near Pandharpur Temple",
                    distance = "450 m",
                    availability = "Open 6 AM - 10 PM"
                ),
                Facility(
                    id = "w_3",
                    name = "Drinking Water Point",
                    category = FacilityType.WATER,
                    latitude = 17.6745,
                    longitude = 75.9125,
                    address = "Near Bus Stand, Pandharpur",
                    distance = "650 m",
                    availability = "Open 24 Hours"
                )
            )

            FacilityType.FOOD -> listOf(
                Facility(
                    id = "f_1",
                    name = "Annachhatra Food Center",
                    category = FacilityType.FOOD,
                    latitude = 17.6730,
                    longitude = 75.9120,
                    address = "Free Mahaprasad Meal Pavilion",
                    distance = "300 m",
                    availability = "Open 11 AM - 9 PM"
                ),
                Facility(
                    id = "f_2",
                    name = "Community Kitchen 2",
                    category = FacilityType.FOOD,
                    latitude = 17.6760,
                    longitude = 75.9140,
                    address = "Warm Meals & Refreshments Booth",
                    distance = "600 m",
                    availability = "Open 24 Hours"
                ),
                Facility(
                    id = "f_3",
                    name = "Pilgrim Meal Pavilion",
                    category = FacilityType.FOOD,
                    latitude = 17.6790,
                    longitude = 75.9150,
                    address = "Hygienic Hot Food Point",
                    distance = "850 m",
                    availability = "Open 7 AM - 10 PM"
                )
            )

            FacilityType.MEDICINE -> listOf(
                Facility(
                    id = "m_1",
                    name = "Senior Aid Medical Camp",
                    category = FacilityType.MEDICINE,
                    latitude = 17.6810,
                    longitude = 75.9040,
                    address = "Doctors & Essential Drugs Available",
                    distance = "250 m",
                    availability = "Open 24 Hours",
                    phone = "108"
                ),
                Facility(
                    id = "m_2",
                    name = "First Aid & Ambulance Post",
                    category = FacilityType.MEDICINE,
                    latitude = 17.6795,
                    longitude = 75.9075,
                    address = "Emergency First Aid Response Point",
                    distance = "500 m",
                    availability = "Open 24 Hours",
                    phone = "108"
                ),
                Facility(
                    id = "m_3",
                    name = "Mobile Health Clinic",
                    category = FacilityType.MEDICINE,
                    latitude = 17.6740,
                    longitude = 75.9090,
                    address = "Free BP & Sugar Checkups",
                    distance = "900 m",
                    availability = "Open 8 AM - 8 PM",
                    phone = "108"
                )
            )

            FacilityType.EMERGENCY_SOS -> listOf(
                Facility(
                    id = "sos_1",
                    name = "Senior Aid SOS Control Room",
                    category = FacilityType.EMERGENCY_SOS,
                    latitude = 17.6775,
                    longitude = 75.9070,
                    address = "Toll Free Helpline Desk",
                    distance = "100 m",
                    availability = "Open 24 Hours",
                    phone = "112"
                ),
                Facility(
                    id = "sos_2",
                    name = "Rapid Volunteer Assistance Post",
                    category = FacilityType.EMERGENCY_SOS,
                    latitude = 17.6790,
                    longitude = 75.9080,
                    address = "Immediate Physical Help Post",
                    distance = "350 m",
                    availability = "Open 24 Hours",
                    phone = "112"
                )
            )

            FacilityType.STAY_NEARBY -> listOf(
                Facility(
                    id = "s_1",
                    name = "Senior Dharamshala / Rest Camp",
                    category = FacilityType.STAY_NEARBY,
                    latitude = 17.6800,
                    longitude = 75.9110,
                    address = "Free Resting Beds & Fan Facilities",
                    distance = "400 m",
                    availability = "Open 24 Hours"
                ),
                Facility(
                    id = "s_2",
                    name = "Wari Pilgrim Overnight Tent",
                    category = FacilityType.STAY_NEARBY,
                    latitude = 17.6820,
                    longitude = 75.9130,
                    address = "Safe Overnight Stay Facility",
                    distance = "800 m",
                    availability = "Open 24 Hours"
                )
            )

            FacilityType.TOILET -> listOf(
                Facility(
                    id = "t_1",
                    name = "Public Toilet Complex 1",
                    category = FacilityType.TOILET,
                    latitude = 17.6790,
                    longitude = 75.9150,
                    address = "Cleaned Hourly, Water Available",
                    distance = "150 m",
                    availability = "Open 24 Hours"
                ),
                Facility(
                    id = "t_2",
                    name = "Mobile Toilet Unit 2",
                    category = FacilityType.TOILET,
                    latitude = 17.6740,
                    longitude = 75.9090,
                    address = "Senior & Wheelchair Accessible",
                    distance = "500 m",
                    availability = "Open 24 Hours"
                )
            )
        }
    }
}
