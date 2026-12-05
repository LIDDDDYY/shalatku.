
package com.example.shalatku

fun getPrayerByName(
    prayers: List<Prayer>,
    name: String
): Prayer? {
    return prayers.find { it.name == name }
}
