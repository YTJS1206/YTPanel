use std::sync::Arc;

use axum::extract::State;

use crate::{
    monitor::MonitorData,
    ytpanel::YTPanel,
    web::response::{ApiError, ApiResponse},
};

pub(super) async fn get_monitor_snapshot(
    State(ytpanel): State<Arc<YTPanel>>,
) -> ApiResponse<MonitorData> {
    ApiResponse::ok(ytpanel.managers().monitor().snapshot())
}

pub(super) async fn get_history(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support monitor history.")
}

pub(super) async fn get_activity(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support player activity history.")
}
