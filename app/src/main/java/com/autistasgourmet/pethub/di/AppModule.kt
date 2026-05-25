package com.autistasgourmet.pethub.di

import android.content.Context
import com.autistasgourmet.pethub.data.repository.*
import com.autistasgourmet.pethub.domain.repository.*
import com.autistasgourmet.pethub.domain.usecase.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Firebase --------------------------------------------------------

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()

    // Repositories --------------------------------------------------------

    @Provides
    @Singleton
    fun provideAuthRepository(firebaseAuth: FirebaseAuth): AuthRepository {
        return AuthRepositoryImpl(firebaseAuth)
    }

    @Provides
    @Singleton
    fun providePetRepository(firestore: FirebaseFirestore): PetRepository {
        return PetRepositoryImpl(firestore)
    }

    @Provides
    @Singleton
    fun provideAdopterProfileRepository(firestore: FirebaseFirestore): AdopterProfileRepository {
        return AdopterProfileRepositoryImpl(firestore)
    }

    @Provides
    @Singleton
    fun provideStorageRepository(storage: FirebaseStorage): StorageRepository {
        return StorageRepositoryImpl(storage)
    }

    @Provides
    @Singleton
    fun provideMatchRepository(firestore: FirebaseFirestore): MatchRepository {
        return MatchRepositoryImpl(firestore)
    }

    @Provides
    @Singleton
    fun provideChatRepository(firestore: FirebaseFirestore): ChatRepository {
        return ChatRepositoryImpl(firestore)
    }

    // Use Cases --------------------------------------------------------

    @Provides
    @Singleton
    fun provideLoginUseCase(repository: AuthRepository): LoginUseCase {
        return LoginUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideRegisterUseCase(repository: AuthRepository): RegisterUseCase {
        return RegisterUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSavePetUseCase(
        repository: PetRepository
    ): SavePetUseCase {
        return SavePetUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideCompleteAdopterProfileUseCase(
        repository: AdopterProfileRepository
    ): CompleteAdopterProfileUseCase {
        return CompleteAdopterProfileUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetAdoptablePetsUseCase(
        repository: PetRepository,
        authRepository: AuthRepository,
        profileRepository: AdopterProfileRepository,
        matchRepository: MatchRepository
    ): GetAdoptablePetsUseCase {
        return GetAdoptablePetsUseCase(repository, authRepository, profileRepository, matchRepository)
    }

    @Provides
    @Singleton
    fun provideExpressInterestUseCase(repository: PetRepository): ExpressInterestUseCase {
        return ExpressInterestUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetPetDetailUseCase(repository: PetRepository): GetPetDetailUseCase {
        return GetPetDetailUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideStreetAnimalRepository(firestore: FirebaseFirestore): StreetAnimalRepository {
        return StreetAnimalRepositoryImpl(firestore)
    }

    @Provides
    @Singleton
    fun provideGetStreetAnimalReportsUseCase(repository: StreetAnimalRepository): GetStreetAnimalReportsUseCase {
        return GetStreetAnimalReportsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetStreetAnimalReportDetailUseCase(repository: StreetAnimalRepository): GetStreetAnimalReportDetailUseCase {
        return GetStreetAnimalReportDetailUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSaveStreetAnimalReportUseCase(repository: StreetAnimalRepository): SaveStreetAnimalReportUseCase {
        return SaveStreetAnimalReportUseCase(repository)
    }
}
