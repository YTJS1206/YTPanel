use std::sync::Arc;

use axum::extract::State;

use crate::{ytpanel::YTPanel, web::response::ApiError};

pub(super) async fn get_map_enabled(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support the map feature.")
}

pub(super) async fn toggle_map(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support the map feature.")
}

pub(super) async fn get_tiles(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support the map feature.")
}
