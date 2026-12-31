package com.example.customartcraftorder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Unit test - chhoti logic ko alag test karna
class CartLogicTest {

    @Test
    fun couponCode_isValid() {
        assertTrue(CartLogic.isCouponValid("CRAFT10"))
        assertTrue(CartLogic.isCouponValid(" craft10 "))
        assertFalse(CartLogic.isCouponValid("WRONG"))
    }

    @Test
    fun discount_isTenPercent() {
        assertEquals(250, CartLogic.discount(2500, true))
        assertEquals(0, CartLogic.discount(2500, false))
    }

    @Test
    fun delivery_isFreeAt3000() {
        assertEquals(250, CartLogic.delivery(2500, 0))
        assertEquals(0, CartLogic.delivery(3000, 0))
        assertEquals(0, CartLogic.delivery(0, 0))
    }

    @Test
    fun grandTotal_withCoupon() {
        // 2500 - 250 discount + 250 delivery = 2500
        assertEquals(2500, CartLogic.grandTotal(2500, true))
        // 5000 - 500 discount + free delivery = 4500
        assertEquals(4500, CartLogic.grandTotal(5000, true))
    }
}
