package com.premierlauncher.utils;

import android.content.Context;
import com.premierlauncher.data.database.AppDao;
import com.premierlauncher.data.database.DockDao;
import com.premierlauncher.data.database.FolderDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BackupRestoreManager_Factory implements Factory<BackupRestoreManager> {
  private final Provider<Context> contextProvider;

  private final Provider<AppDao> appDaoProvider;

  private final Provider<FolderDao> folderDaoProvider;

  private final Provider<DockDao> dockDaoProvider;

  public BackupRestoreManager_Factory(Provider<Context> contextProvider,
      Provider<AppDao> appDaoProvider, Provider<FolderDao> folderDaoProvider,
      Provider<DockDao> dockDaoProvider) {
    this.contextProvider = contextProvider;
    this.appDaoProvider = appDaoProvider;
    this.folderDaoProvider = folderDaoProvider;
    this.dockDaoProvider = dockDaoProvider;
  }

  @Override
  public BackupRestoreManager get() {
    return newInstance(contextProvider.get(), appDaoProvider.get(), folderDaoProvider.get(), dockDaoProvider.get());
  }

  public static BackupRestoreManager_Factory create(Provider<Context> contextProvider,
      Provider<AppDao> appDaoProvider, Provider<FolderDao> folderDaoProvider,
      Provider<DockDao> dockDaoProvider) {
    return new BackupRestoreManager_Factory(contextProvider, appDaoProvider, folderDaoProvider, dockDaoProvider);
  }

  public static BackupRestoreManager newInstance(Context context, AppDao appDao,
      FolderDao folderDao, DockDao dockDao) {
    return new BackupRestoreManager(context, appDao, folderDao, dockDao);
  }
}
