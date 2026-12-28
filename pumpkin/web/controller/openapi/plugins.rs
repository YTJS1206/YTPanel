use std::sync::Arc;

use axum::extract::State;

use crate::{ytpanel::YTPanel, web::response::ApiError};

pub(in crate::web::controller) async fn get_plugins(
    State(_ytpanel): State<Arc<YTPanel>>,
) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support plugin management.")
}

pub(in crate::web::controller) async fn get_plugin_icon(
    State(_ytpanel): State<Arc<YTPanel>>,
) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support plugin management.")
}
