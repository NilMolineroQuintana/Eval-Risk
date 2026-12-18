package nil.eval.risk

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.google.android.gms.location.ActivityRecognition
import com.google.android.gms.location.ActivityRecognitionClient
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.installations.FirebaseInstallations
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import nil.eval.risk.data.EvalDatabase
import nil.eval.risk.data.dao.AlertDao
import nil.eval.risk.data.dao.ContextSnapshotDao
import nil.eval.risk.data.repository.ActivityRepositoryImpl
import nil.eval.risk.data.repository.AlertRepositoryImpl
import nil.eval.risk.data.repository.AuthRepositoryImpl
import nil.eval.risk.data.repository.LinkRepositoryImpl
import nil.eval.risk.data.repository.LocationRepositoryImpl
import nil.eval.risk.data.repository.PreferencesManager
import nil.eval.risk.data.repository.TelemetryRepositoryImpl
import nil.eval.risk.data.repository.UserRepositoryImpl
import nil.eval.risk.domain.interfaces.ActivityRepository
import nil.eval.risk.domain.interfaces.AlertRepository
import nil.eval.risk.domain.interfaces.AuthRepository
import nil.eval.risk.domain.interfaces.LinkRepository
import nil.eval.risk.domain.interfaces.LocationRepository
import nil.eval.risk.domain.interfaces.TelemetryRepository
import nil.eval.risk.domain.interfaces.UserRepository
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
    fun provideFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseInstallations(): FirebaseInstallations =
        FirebaseInstallations.getInstance()

    @Provides
    @Singleton
    fun provideUserRepository(
        auth: FirebaseAuth,
        firestore: FirebaseFirestore,
        preferencesManager: PreferencesManager,
        installations: FirebaseInstallations
    ): UserRepository =
        UserRepositoryImpl(auth, firestore, preferencesManager, installations)

    @Provides
    @Singleton
    fun provideLinkRepository(
        auth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): LinkRepository =
        LinkRepositoryImpl(auth, firestore)

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("eval_preferences", Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun providePreferencesManager(sharedPreferences: SharedPreferences): PreferencesManager =
        PreferencesManager(sharedPreferences)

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
        ).addMigrations(EvalDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideContextSnapshotDao(database: EvalDatabase): ContextSnapshotDao =
        database.contextSnapshotDao()

    @Provides
    @Singleton
    fun provideAlertDao(database: EvalDatabase): AlertDao =
        database.alertDao()

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(@ApplicationContext context: Context): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @Provides
    @Singleton
    fun provideGeofencingClient(@ApplicationContext context: Context): GeofencingClient =
        LocationServices.getGeofencingClient(context)

    @Provides
    @Singleton
    fun provideActivityRecognitionClient(@ApplicationContext context: Context): ActivityRecognitionClient =
        ActivityRecognition.getClient(context)

    @Provides
    @Singleton
    fun provideActivityRepository(
        @ApplicationContext context: Context,
        activityClient: ActivityRecognitionClient,
        preferencesManager: PreferencesManager
    ): ActivityRepository =
        ActivityRepositoryImpl(context, activityClient, preferencesManager)

    @Provides
    @Singleton
    fun provideTelemetryRepository(
        dao: ContextSnapshotDao,
        auth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): TelemetryRepository =
        TelemetryRepositoryImpl(dao, auth, firestore)

    @Provides
    @Singleton
    fun provideAlertRepository(
        dao: AlertDao,
        auth: FirebaseAuth
    ): AlertRepository =
        AlertRepositoryImpl(dao, auth)
}