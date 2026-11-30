package br.com.agnello.estoque.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Produto::class], version = 1, exportSchema = false)
abstract class VinheriaDatabase : RoomDatabase() {

    abstract fun produtoDao(): ProdutoDao

    companion object {
        @Volatile
        private var instancia: VinheriaDatabase? = null

        fun getInstance(context: Context): VinheriaDatabase {
            return instancia ?: synchronized(this) {
                val novoBanco = Room.databaseBuilder(
                    context.applicationContext,
                    VinheriaDatabase::class.java,
                    "vinheria_estoque.db"
                ).build()
                instancia = novoBanco
                novoBanco
            }
        }
    }
}