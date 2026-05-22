package com.example.a207422_xurunkang_drdek_lab01



import android.content.Context

import androidx.lifecycle.ViewModel

import androidx.lifecycle.ViewModelProvider

import androidx.lifecycle.viewModelScope

import androidx.room.Dao

import androidx.room.Database

import androidx.room.Entity

import androidx.room.Insert

import androidx.room.OnConflictStrategy

import androidx.room.PrimaryKey

import androidx.room.Query

import androidx.room.Room

import androidx.room.RoomDatabase

import kotlinx.coroutines.flow.Flow

import kotlinx.coroutines.flow.MutableStateFlow

import kotlinx.coroutines.flow.SharingStarted

import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.flow.asStateFlow

import kotlinx.coroutines.flow.stateIn

import kotlinx.coroutines.flow.update

import kotlinx.coroutines.launch








@Entity(tableName = "coffee_table")

data class CoffeeEntity(

    @PrimaryKey(autoGenerate = true)

    val id: Int = 0,

    val brewMethod: String,

    val bean: String

)









@Dao

interface CoffeeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)

    suspend fun insert(coffee: CoffeeEntity)



    @Query("SELECT * FROM coffee_table ORDER BY id DESC")

    fun getAll(): Flow<List<CoffeeEntity>>

}






@Database(entities = [CoffeeEntity::class], version = 1, exportSchema = false)

abstract class CoffeeDatabase : RoomDatabase() {

    abstract fun coffeeDao(): CoffeeDao



    companion object {

        @Volatile

        private var Instance: CoffeeDatabase? = null



        fun getDatabase(context: Context): CoffeeDatabase {

            return Instance ?: synchronized(this) {

                Room.databaseBuilder(

                    context,

                    CoffeeDatabase::class.java,

                    "coffee_database"

                ).build().also { Instance = it }

            }

        }

    }

}





class CoffeeRepository(private val coffeeDao: CoffeeDao) {

    val allCoffees: Flow<List<CoffeeEntity>> = coffeeDao.getAll()



    suspend fun insertCoffee(coffee: CoffeeEntity) {

        coffeeDao.insert(coffee)

    }

}





data class AppState(

    val selectedBrewMethod: String = "None Selected",

    val selectedBean: String = "None Selected"

)



class SharedViewModel(private val repository: CoffeeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AppState())

    val uiState: StateFlow<AppState> = _uiState.asStateFlow()





    val coffeeDatabaseList: StateFlow<List<CoffeeEntity>> =

        repository.allCoffees.stateIn(

            scope = viewModelScope,

            started = SharingStarted.WhileSubscribed(5000),

            initialValue = emptyList()

        )



    fun selectBrewMethod(method: String) {

        _uiState.update { it.copy(selectedBrewMethod = method) }

    }



    fun selectBean(bean: String) {

        _uiState.update { it.copy(selectedBean = bean) }

    }





    fun saveToDatabase() {

        viewModelScope.launch {

            val currentMethod = _uiState.value.selectedBrewMethod

            val currentBean = _uiState.value.selectedBean



            if (currentMethod != "None Selected" && currentBean != "None Selected") {

                val newRecord = CoffeeEntity(brewMethod = currentMethod, bean = currentBean)

                repository.insertCoffee(newRecord)

            }

        }

    }

}



class SharedViewModelFactory(private val repository: CoffeeRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(SharedViewModel::class.java)) {

            return SharedViewModel(repository) as T

        }

        throw IllegalArgumentException("Unknown ViewModel class")

    }

}