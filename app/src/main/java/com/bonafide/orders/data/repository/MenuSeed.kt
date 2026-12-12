package com.bonafide.orders.data.repository

import com.bonafide.orders.data.local.entity.MenuItemEntity
import com.bonafide.orders.domain.model.BowlSize
import com.bonafide.orders.domain.model.MenuCategory

/**
 * Initial menu taken from the printed Bonafide menu.
 * Default bowl rule: Special Cake Bowl = BIG, everything else = SMALL (admin can change later).
 * Phase 2 will make the menu editable by admin and synced via Firestore.
 */
object MenuSeed {
    private fun waffle(id: Int, name: String, price: Int) =
        MenuItemEntity(id, name, MenuCategory.MINI_STICK_WAFFLE, price, BowlSize.SMALL, true)

    private fun brownie(id: Int, name: String, price: Int) =
        MenuItemEntity(id, name, MenuCategory.SPECIAL_BROWNIE, price, BowlSize.SMALL, true)

    private fun cakeBowl(id: Int, name: String, price: Int) =
        MenuItemEntity(id, name, MenuCategory.SPECIAL_CAKE_BOWL, price, BowlSize.BIG, true)

    val items: List<MenuItemEntity> = listOf(
        waffle(1, "Dark Chocolate", 69),
        waffle(2, "Milk Chocolate", 69),
        waffle(3, "White Chocolate", 79),
        waffle(4, "Oreo (Dark/Milk)", 89),
        waffle(5, "Kitkat (Dark/Milk)", 89),
        waffle(6, "Oreo (White)", 99),
        waffle(7, "Kitkat (White)", 99),
        waffle(8, "Red Velvet", 109),
        waffle(9, "Blueberry", 109),
        waffle(10, "Triple Chocolate", 109),
        waffle(11, "Nutella Overload", 109),
        waffle(12, "Biscoff", 119),

        brownie(21, "Chocolate Brownie", 99),
        brownie(22, "Triple Chocolate Brownie", 119),
        brownie(23, "Nutella Brownie", 139),
        brownie(24, "Biscoff Brownie", 149),

        cakeBowl(31, "Milk & White Chocolate Bowl", 169),
        cakeBowl(32, "Triple Chocolate Bowl", 200),
        cakeBowl(33, "Oreo Bowl", 249),
        cakeBowl(34, "Kitkat Bowl", 249),
        cakeBowl(35, "Nutella Bowl", 260),
        cakeBowl(36, "Kinder Joy Bowl", 299),
        cakeBowl(37, "Kinder + Kitkat Bowl", 299),
        cakeBowl(38, "Kinder + Nutella Bowl", 350),
    )
}
