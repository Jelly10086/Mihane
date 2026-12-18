package rinn.rei.mihane.di

import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import rinn.rei.mihane.R
import rinn.rei.mihane.data.api.MihomoConnectionManager
import rinn.rei.mihane.data.api.RuleLatencyTester
import rinn.rei.mihane.data.database.AppDatabase
import rinn.rei.mihane.data.repository.OverrideJsonStore
import rinn.rei.mihane.data.repository.ProfileProcessor
import rinn.rei.mihane.data.repository.SubscriptionProxyResolver
import rinn.rei.mihane.data.repository.SubscriptionRepositoryImpl
import rinn.rei.mihane.domain.repository.SubscriptionRepository
import rinn.rei.mihane.service.ProfileWorkerClient

/**
 * data 层 Koin 装配：仓库 / 存储 / 处理器。
 * Android 单例（AppDatabase / PlatformStorage / 各控制器）由 `androidPlatformModule` 提供；
 * ProfileFileManager 实现由 `androidAppModule` 绑定。
 */
val dataModule = module {
    // SupervisorJob 只隔离兄弟协程，救不了协程自己：未捕获异常会冒到默认 handler 打崩进程。
    // 各消费方仍要在 collect 体内自行兜住副作用（见 SubscriptionRepositoryImpl），这里是最后一道网
    single<CoroutineScope> {
        val handler = CoroutineExceptionHandler { _, e ->
            Log.e("AppScope", "uncaught in shared scope", e)
        }
        CoroutineScope(SupervisorJob() + Dispatchers.Default + handler)
    }

    single { get<AppDatabase>().importedDao() }
    single { get<AppDatabase>().pendingDao() }
    single { get<AppDatabase>().selectionDao() }

    single { OverrideJsonStore(get(), get()) }
    single { ProfileWorkerClient(androidContext()) }
    single { SubscriptionProxyResolver(get(), get()) }
    single { RuleLatencyTester() }
    single { MihomoConnectionManager(get()) }

    single { SubscriptionRepositoryImpl(get(), get(), get(), get(), get(), get(), get()) }
    single<SubscriptionRepository> { get<SubscriptionRepositoryImpl>() }

    factory {
        ProfileProcessor(
            repo = get(),
            context = androidContext(),
            worker = get(),
            overrideStore = get(),
            defaultProfileName = androidContext().getString(R.string.subscription_default_name),
            proxyResolver = get(),
        )
    }
}
