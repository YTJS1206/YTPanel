use std::{path::PathBuf, sync::Arc};

use pumpkin::plugin::Context;
use thiserror::Error;
use tokio_util::sync::CancellationToken;

use crate::{
    config::YTPanelConfig,
    downloads::DownloadRegistry,
    managers::{ManagerContext, ManagerLifecycleError, Managers},
    storage::{Storage, StorageError},
    terminal::SHORTCUTS,
    utils::time::Uptimer,
};

pub struct YTPanel {
    context: Arc<Context>,
    storage: Arc<Storage>,
    uptimer: Uptimer,
    shutdown: CancellationToken,
    managers: Managers,
    downloads: DownloadRegistry,
}

#[derive(Debug, Error)]
pub(crate) enum YTPanelInitError {
    #[error("failed to initialize YTPanel storage: {0}")]
    Storage(#[from] StorageError),
    #[error("failed to initialize YTPanel managers: {0}")]
    Managers(#[from] ManagerLifecycleError),
}

impl YTPanel {
    pub const VERSION: &str = env!("CARGO_PKG_VERSION");

    pub(crate) async fn initialize(context: Arc<Context>) -> Result<Arc<Self>, YTPanelInitError> {
        let uptimer = Uptimer::new();
        let storage = Arc::new(Storage::open(PathBuf::from("ytpanel")).await?);
        if let Err(error) = storage.seed_json(&SHORTCUTS).await {
            tracing::warn!(%error, "Failed to initialize terminal shortcuts");
        }
        let shutdown = CancellationToken::new();
        let ytpanel = Arc::new_cyclic(move |ytpanel| {
            let manager_context = ManagerContext::new(ytpanel.clone(), shutdown.clone());
            Self {
                context,
                storage,
                uptimer,
                shutdown,
                managers: Managers::new(manager_context),
                downloads: DownloadRegistry::default(),
            }
        });

        ytpanel.managers.start().await?;
        Ok(ytpanel)
    }

    #[allow(dead_code)]
    pub fn context(&self) -> Arc<Context> {
        Arc::clone(&self.context)
    }

    pub fn config(&self) -> Arc<YTPanelConfig> {
        self.managers().config().get()
    }

    #[allow(dead_code)]
    pub(crate) fn storage(&self) -> Arc<Storage> {
        Arc::clone(&self.storage)
    }

    pub(crate) fn uptimer(&self) -> &Uptimer {
        &self.uptimer
    }

    pub(crate) fn managers(&self) -> &Managers {
        &self.managers
    }

    pub(crate) fn downloads(&self) -> &DownloadRegistry {
        &self.downloads
    }

    pub(crate) async fn shutdown(&self) -> Result<(), ManagerLifecycleError> {
        self.shutdown.cancel();
        self.managers.shutdown().await
    }
}

impl Drop for YTPanel {
    fn drop(&mut self) {
        // Wake manager tasks even if the host drops the plugin without completing async shutdown.
        self.shutdown.cancel();
    }
}
