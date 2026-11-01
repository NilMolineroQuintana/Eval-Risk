package nil.eval.risk

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import nil.eval.risk.data.EvalDatabase
import nil.eval.risk.data.repository.AuthRepositoryImpl
import nil.eval.risk.data.repository.LocationRepositoryImpl
import nil.eval.risk.domain.interfaces.AuthRepository
import nil.eval.risk.domain.interfaces.LocationRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth =
        FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideAuthRepository(auth: FirebaseAuth): AuthRepository =
        AuthRepositoryImpl(auth)

    @Provides
    @Singleton
    fun provideLocationRepository(): LocationRepository =
        LocationRepositoryImpl()

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): EvalDatabase {
        return Room.databaseBuilder(
            context,
            EvalDatabase::class.java,
            "eval_database"
        ).build()
    }
}