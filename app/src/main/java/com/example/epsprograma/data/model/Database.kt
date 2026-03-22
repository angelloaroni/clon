package com.example.epsprograma.data.model

// ✅ ACTUALIZADO — versión incrementada a 4 para corregir el crash de Room
// "cannot verify data integrity" que ocurría al cambiar el schema

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.epsprograma.data.local.ActividadPredio
import com.example.epsprograma.data.local.CondicionPredio
import com.example.epsprograma.data.local.CondicionPredioDAO
import com.example.epsprograma.data.local.ConexionAguaPredio
import com.example.epsprograma.data.local.DatosConexionImpedimentos
import com.example.epsprograma.data.local.EstadoCaja
import com.example.epsprograma.data.local.EstadoCajaDesague
import com.example.epsprograma.data.local.Ficha
import com.example.epsprograma.data.local.GeoPredio
import com.example.epsprograma.data.local.GeoreferenciaConexion
import com.example.epsprograma.data.local.GeoreferenciaDesague
import com.example.epsprograma.data.local.InspeccionDesague
import com.example.epsprograma.data.local.LugarConexion
import com.example.epsprograma.data.local.MedidorPredio
import com.example.epsprograma.data.local.SituacionConexion
import com.example.epsprograma.data.local.TipoPredio
import com.example.epsprograma.data.local.UbicacionConexion
import com.example.epsprograma.data.local.UbicacionConexionDesague
import com.example.epsprograma.data.local.UsoDesague
import com.example.epsprograma.data.local.Usuario
import com.example.epsprograma.data.local.Verificado
import com.example.epsprograma.data.local.FichaDao
import com.example.epsprograma.data.local.InfoFichaDao
import com.example.epsprograma.data.local.Suministro
import com.example.epsprograma.data.local.UsuarioDao
import com.example.epsprograma.data.local.evidencia

@Database(
    entities = [
        Usuario::class,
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
        evidencia::class,
        Suministro::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fichaDao(): FichaDao
    abstract fun usuarioDao(): UsuarioDao

    abstract fun InfoFichaDao(): InfoFichaDao

    abstract fun condicionPredioDao(): CondicionPredioDAO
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