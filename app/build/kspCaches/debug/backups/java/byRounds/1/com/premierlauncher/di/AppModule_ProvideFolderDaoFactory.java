package com.premierlauncher.di;

import com.premierlauncher.data.database.FolderDao;
import com.premierlauncher.data.database.LauncherDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class AppModule_ProvideFolderDaoFactory implements Factory<FolderDao> {
  private final Provider<LauncherDatabase> dbProvider;

  public AppModule_ProvideFolderDaoFactory(Provider<LauncherDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public FolderDao get() {
    return provideFolderDao(dbProvider.get());
  }

  public static AppModule_ProvideFolderDaoFactory create(Provider<LauncherDatabase> dbProvider) {
    return new AppModule_ProvideFolderDaoFactory(dbProvider);
  }

  public static FolderDao provideFolderDao(LauncherDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideFolderDao(db));
  }
}
