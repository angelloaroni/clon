package com.example.epsprograma.data.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.epsprograma.data.local.*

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
        Suministro::class,
        FichaPlanoPeMiCausa::class,
        Otro::class          // FIX #5: tabla `otro` registrada
    ],
    version = 16,            // bumped por adición de Otro
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fichaDao(): FichaDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun InfoFichaDao(): InfoFichaDao
    abstract fun condicionPredioDao(): CondicionPredioDAO
    abstract fun medidorPredioDao(): MedidorPredioDAO
    abstract fun suministroDao(): SuministraoDao
    abstract fun verificadoDao(): VerificadorDAO
    abstract fun infoGeo(): infoGeo
    abstract fun otroDao(): OtroDao     // FIX #5

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val seedCallback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL(
                    "INSERT OR IGNORE INTO Suministro (id_suministro, id_ruta, codigo_usuario, " +
                            "nombre_completo, direccion, referencia_direccion, latitud_predio, longitud_predio) " +
                            "VALUES (1, NULL, NULL, NULL, NULL, NULL, NULL, NULL)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "EPS"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(seedCallback)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}