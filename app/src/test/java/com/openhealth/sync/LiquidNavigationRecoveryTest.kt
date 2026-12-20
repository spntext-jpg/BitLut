package com.openhealth.sync.premium

import org.junit.Assert.assertEquals
import org.junit.Test

class LiquidNavigationRecoveryTest {
    @Test
    fun missingNavigationDoesNotReduceViewport() {
        assertEquals(
            800,
            DashboardViewportMath.availableHeight(
                800,
                100,
                DashboardViewportMath.NoNavigation,
                8,
            ),
        )
    }

    @Test
    fun missingContentPositionDoesNotCollapseViewport() {
        assertEquals(
            800,
            DashboardViewportMath.availableHeight(
                800,
                DashboardViewportMath.NoNavigation,
                700,
                8,
            ),
        )
    }

    @Test
    fun overlayNavigationReservesActualMeasuredSpace() {
        assertEquals(
            592,
            DashboardViewportMath.availableHeight(
                800,
                100,
                700,
                8,
            ),
        )
    }

    @Test
    fun scaffoldDoesNotReserveNavigationTwice() {
        assertEquals(
            550,
            DashboardViewportMath.availableHeight(
                550,
                100,
                700,
                8,
            ),
        )
    }

    @Test
    fun refreshTranslationCannotIncreaseAvailableSpace() {
        val normal = DashboardViewportMath.availableHeight(
            800,
            100,
            700,
            8,
        )

        val translated = DashboardViewportMath.availableHeight(
            800,
            140,
            700,
            8,
        )

        assertEquals(normal - 40, translated)
    }

    @Test
    fun negativeSpaceDoesNotProduceInvalidConstraints() {
        assertEquals(
            0,
            DashboardViewportMath.availableHeight(
                100,
                500,
                200,
                8,
            ),
        )
    }

    @Test
    fun largeCoordinatesDoNotOverflow() {
        assertEquals(
            0,
            DashboardViewportMath.availableHeight(
                800,
                Int.MAX_VALUE,
                1,
                8,
            ),
        )
    }

    @Test
    fun largeFontsUseCompactNavigationMargins() {
        assertEquals(
            5,
            DashboardViewportMath.navigationMargin(411, 2.0f),
        )
    }

    @Test
    fun narrowDisplaysRetainNavigationWidth() {
        assertEquals(
            5,
            DashboardViewportMath.navigationMargin(320, 1.0f),
        )
    }
}
