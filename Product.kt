package com.jiupu.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 商品档案
 * 库存以「最小单位」存储（瓶 或 斤）
 * 支持 箱 / 瓶 / 桶 / 斤 混合换算
 */
@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,                        // 商品名称，如「茅台飞天 53度」
    val brand: String = "",                  // 品牌
    val degree: String = "",                 // 度数
    val volume: String = "",                 // 容量描述，如 500ml

    /** 最小单位：瓶 或 斤 */
    val baseUnit: String = "瓶",             // "瓶" 或 "斤"

    /** 1箱 = 多少最小单位（0表示不使用箱） */
    val unitsPerCase: Int = 6,

    /** 1桶 = 多少最小单位（0表示不使用桶） */
    val unitsPerBarrel: Int = 0,

    val defaultPurchasePrice: Double = 0.0,  // 默认进货价（按最小单位）
    val retailPrice: Double = 0.0,           // 零售价（按最小单位）

    /** 当前库存（最小单位数量） */
    val stockUnits: Int = 0,

    /** 库存预警阈值（最小单位） */
    val alertThreshold: Int = 12,

    val remark: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
) {
    /**
     * 把最小单位数量换算成可读的 箱/桶/瓶(或斤) 显示
     * 优先显示整箱/整桶，剩余用最小单位
     */
    fun stockDisplay(): String {
        if (stockUnits <= 0) return "0${baseUnit}"

        val parts = mutableListOf<String>()
        var remaining = stockUnits

        // 先算桶
        if (unitsPerBarrel > 0) {
            val barrels = remaining / unitsPerBarrel
            if (barrels > 0) {
                parts.add("${barrels}桶")
                remaining %= unitsPerBarrel
            }
        }

        // 再算箱
        if (unitsPerCase > 0) {
            val cases = remaining / unitsPerCase
            if (cases > 0) {
                parts.add("${cases}箱")
                remaining %= unitsPerCase
            }
        }

        // 剩余最小单位
        if (remaining > 0 || parts.isEmpty()) {
            parts.add("${remaining}${baseUnit}")
        }

        return parts.joinToString("")
    }

    fun isLowStock(): Boolean = stockUnits <= alertThreshold

    /** 计算给定 箱、桶、最小单位 对应的总最小单位数 */
    fun calcTotalUnits(cases: Int = 0, barrels: Int = 0, units: Int = 0): Int {
        return cases * unitsPerCase + barrels * unitsPerBarrel + units
    }
}
