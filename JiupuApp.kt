package com.jiupu.manager

import android.app.Application
import com.jiupu.manager.data.AppDatabase
import com.jiupu.manager.data.repository.InventoryRepository

class JiupuApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { InventoryRepository(database) }
}
