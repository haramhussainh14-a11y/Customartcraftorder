package com.example.customartcraftorder

// CartLogic.kt - Cart ke hisaab ki simple logic, unit test ke liye alag file
object CartLogic {
    fun isCouponValid(code: String): Boolean {
        return code.trim().uppercase() == "CRAFT10"
    }

    fun discount(subtotal: Int, couponApplied: Boolean): Int {
        return if (couponApplied) subtotal * 10 / 100 else 0
    }

    fun delivery(subtotal: Int, discount: Int): Int {
        return if (subtotal == 0 || subtotal - discount >= 3000) 0 else 250
    }

    fun grandTotal(subtotal: Int, couponApplied: Boolean): Int {
        val discount = discount(subtotal, couponApplied)
        return subtotal - discount + delivery(subtotal, discount)
    }
}
