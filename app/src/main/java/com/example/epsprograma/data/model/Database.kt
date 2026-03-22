package com.example.epsprograma.data.model


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.epsprograma.data.local.*

@Database(
    entities = [
        Usuario::class,
        Suministro::class,
        Ficha::class,
        TipoPredio::class,
        ActividadPredio::class,
        GeoPredio::class,
        CondicionPredio::class,
        MedidorPredio::class,
        UbicacionConexion::class,
        GeoreferenciaConexion::class,
        SituacionConexion::class,
        EstadoCaja::class,
        LugarConexion::class,
        DatosConexionImpedimentos::class,
        ConexionAguaPredio::class,
        EstadoCajaDesague::class,
        UbicacionConexionDesague::class,
        GeoreferenciaDesague::class,
        UsoDesague::class,
        InspeccionDesague::class,
        Verificado::class,
        evidencia::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fichaDao(): FichaDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "EPS"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}