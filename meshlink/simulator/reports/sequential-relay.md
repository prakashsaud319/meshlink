# SIMULATION — NOT LIVE NETWORK DATA

Seed: 42. Policy: spray.

- generated: 1
- delivered: 1
- confirmed: 1
- deliveryRatio: 1
- expirationRatio: 0
- medianDeliveryTicks: 8
- p95DeliveryTicks: 8
- transfers: 3
- averageTransfersPerMessage: 3
- receiptTransfers: 3
- duplicateBytes: 0
- peakStorageBytes: 1024
- droppedForStorage: 0
- acknowledgementReturnRate: 1
- communicationWorkloadBytes: 960
- generatedBytes: 256

## Assumptions

- Discrete ticks, not measured seconds
- Durable storage modeled, not a crash-consistency implementation
- No encryption/security or radio model
- Inventory exchange overhead omitted
- No hardware battery estimate
- One modeled byte capacity per direction per tick; receipt pass adds up to 64 bytes
- Movement is a bounded random walk; radio interference is not modeled

No physical delivery, radio range or battery measurements are represented.
