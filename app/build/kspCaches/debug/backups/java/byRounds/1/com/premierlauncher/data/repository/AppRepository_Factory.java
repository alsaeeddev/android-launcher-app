package com.premierlauncher.data.repository;

import android.content.Context;
import com.premierlauncher.data.database.AppDao;
import com.premierlauncher.data.database.AppLockDao;
import com.premierlauncher.data.database.DockDao;
import com.premierlauncher.data.database.FolderDao;
import com.premierlauncher.utils.IconCache;
import com.premierlauncher.utils.PackageUtils;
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
public final class AppRepository_Factory implements Factory<AppRepository> {
  private final Provider<Context> contextProvider;

  private final Provider<AppDao> appDaoProvider;

  private final Provider<FolderDao> folderDaoProvider;

  private final Provider<DockDao> dockDaoProvider;

  private final Provider<AppLockDao> appLockDaoProvider;

  private final Provider<IconCache> iconCacheProvider;

  private final Provider<PackageUtils> packageUtilsProvider;

  public AppRepository_Factory(Provider<Context> contextProvider, Provider<AppDao> appDaoProvider,
      Provider<FolderDao> folderDaoProvider, Provider<DockDao> dockDaoProvider,
      Provider<AppLockDao> appLockDaoProvider, Provider<IconCache> iconCacheProvider,
      Provider<PackageUtils> packageUtilsProvider) {
    this.contextProvider = contextProvider;
    this.appDaoProvider = appDaoProvider;
    this.folderDaoProvider = folderDaoProvider;
    this.dockDaoProvider = dockDaoProvider;
    this.appLockDaoProvider = appLockDaoProvider;
    this.iconCacheProvider = iconCacheProvider;
    this.packageUtilsProvider = packageUtilsProvider;
  }

  @Override
  public AppRepository get() {
    return newInstance(contextProvider.get(), appDaoProvider.get(), folderDaoProvider.get(), dockDaoProvider.get(), appLockDaoProvider.get(), iconCacheProvider.get(), packageUtilsProvider.get());
  }

  public static AppRepository_Factory create(Provider<Context> contextProvider,
      Provider<AppDao> appDaoProvider, Provider<FolderDao> folderDaoProvider,
      Provider<DockDao> dockDaoProvider, Provider<AppLockDao> appLockDaoProvider,
      Provider<IconCache> iconCacheProvider, Provider<PackageUtils> packageUtilsProvider) {
    return new AppRepository_Factory(contextProvider, appDaoProvider, folderDaoProvider, dockDaoProvider, appLockDaoProvider, iconCacheProvider, packageUtilsProvider);
  }

  public static AppRepository newInstance(Context context, AppDao appDao, FolderDao folderDao,
      DockDao dockDao, AppLockDao appLockDao, IconCache iconCache, PackageUtils packageUtils) {
    return new AppRepository(context, appDao, folderDao, dockDao, appLockDao, iconCache, packageUtils);
  }
}
