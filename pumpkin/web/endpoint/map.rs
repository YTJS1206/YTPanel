use std::sync::Arc;

use crate::ytpanel::YTPanel;

use super::{Endpoint, EndpointError, WsSession};

pub(super) struct MapEndpoint {
    #[allow(dead_code)]
    ytpanel: Arc<YTPanel>,
}

impl MapEndpoint {
    pub(super) fn new(ytpanel: Arc<YTPanel>) -> Self {
        Self { ytpanel }
    }
}

impl Endpoint for MapEndpoint {
    async fn on_connect(&self, _session: &WsSession) -> Result<(), EndpointError> {
        Err(EndpointError::ServiceUnavailable(
            "Pumpkin does not support the map feature.",
        ))
    }
}
