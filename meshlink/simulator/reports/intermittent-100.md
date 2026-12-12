# SIMULATION — NOT LIVE NETWORK DATA

Seed: 42. Policy: spray.

- generated: 50
- delivered: 20
- confirmed: 20
- deliveryRatio: 0.4
- expirationRatio: 0.6
- medianDeliveryTicks: 7
- p95DeliveryTicks: 51
- transfers: 170
- averageTransfersPerMessage: 3.4
- receiptTransfers: 1980
- duplicateBytes: 0
- peakStorageBytes: 55808
- droppedForStorage: 0
- acknowledgementReturnRate: 1
- communicationWorkloadBytes: 170240
- generatedBytes: 12800

## Assumptions

- Discrete ticks, not measured seconds
- Durable storage modeled, not a crash-consistency implementation
- No encryption/security or radio model
- Inventory exchange overhead omitted
- No hardware battery estimate
- One modeled byte capacity per direction per tick; receipt pass adds up to 64 bytes
- Movement is a bounded random walk; radio interference is not modeled

No physical delivery, radio range or battery measurements are represented.
