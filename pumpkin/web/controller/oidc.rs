use std::sync::Arc;

use axum::extract::State;

use crate::{ytpanel::YTPanel, web::response::ApiError};

pub(super) async fn login(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support OIDC.")
}

pub(super) async fn callback(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support OIDC.")
}

pub(super) async fn bind_new_user(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support OIDC.")
}

pub(super) async fn get_config(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support OIDC.")
}

pub(super) async fn get_allowed_users(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support OIDC.")
}

pub(super) async fn add_allowed_user(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support OIDC.")
}

pub(super) async fn remove_allowed_user(State(_ytpanel): State<Arc<YTPanel>>) -> ApiError {
    ApiError::service_unavailable("Pumpkin does not support OIDC.")
}
