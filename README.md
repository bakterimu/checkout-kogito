# Checkout Marketplace — Kogito + Quarkus

Proses BPMN untuk alur **checkout** di marketplace, dibangun dengan **Kogito** di atas **Quarkus**. Dari satu file `checkout.bpmn2`, Kogito otomatis meng-generate REST API dan menjalankan orkestrasi service-nya.

## Alur proses (BPMN)

```
Start
  └─▶ [Validasi Stok]  (Service Task -> InventoryService.checkStock)
        └─▶ <Stok Tersedia?>  (Exclusive Gateway)
              ├─ Tidak ─▶ [set OUT_OF_STOCK] ─▶ End (Rejected: Stock)
              └─ Ya ───▶ [Proses Pembayaran]  (Service Task -> PaymentService.charge)
                            └─▶ <Pembayaran Berhasil?>  (Exclusive Gateway)
                                  ├─ Tidak ─▶ [set PAYMENT_FAILED] ─▶ End (Rejected: Payment)
                                  └─ Ya ───▶ [Atur Pengiriman] (Service Task -> ShippingService.arrangeShipment)
                                                └─▶ [set CONFIRMED] ─▶ End (Order Confirmed)
```

Ada **3 Service Task**, **2 Exclusive Gateway** (percabangan keputusan), dan **3 Script Task** untuk menandai status akhir.

## Service yang digunakan

Setiap Service Task di BPMN memanggil sebuah **CDI bean** (`@ApplicationScoped`) lewat pola
`interface = <FQCN class>` + `operation = <nama method>`. Kogito membuat jembatannya saat build.

| Service Task        | CDI Bean            | Method            | Input          | Output (variable)  |
|---------------------|---------------------|-------------------|----------------|--------------------|
| Validasi Stok       | `InventoryService`  | `checkStock`      | `CheckoutOrder`| `stockAvailable` (Boolean) |
| Proses Pembayaran   | `PaymentService`    | `charge`          | `CheckoutOrder`| `paymentApproved` (Boolean) |
| Atur Pengiriman     | `ShippingService`   | `arrangeShipment` | `CheckoutOrder`| `trackingCode` (String) |

Variabel hasil tiap service dipakai sebagai kondisi di gateway berikutnya
(mis. `return stockAvailable;` dan `return !stockAvailable;`).

## Process variables

| Variabel          | Tipe            | Peran                                    |
|-------------------|-----------------|------------------------------------------|
| `order`           | `CheckoutOrder` | input dari client (JSON body)            |
| `stockAvailable`  | `Boolean`       | hasil validasi stok                      |
| `paymentApproved` | `Boolean`       | hasil pembayaran                         |
| `trackingCode`    | `String`        | nomor resi (hanya di jalur sukses)       |
| `status`          | `String`        | hasil akhir: CONFIRMED / OUT_OF_STOCK / PAYMENT_FAILED |
## REST API yang otomatis di-generate

`processId` = `checkout`, jadi Kogito membuat:

- `POST /checkout` — mulai instance baru (kirim `order` sebagai JSON)
- `GET /checkout` — daftar instance aktif
- `GET /checkout/{id}` — detail satu instance
- `DELETE /checkout/{id}` — batalkan instance

Contoh start (happy path):

```bash
curl -X POST http://localhost:8080/checkout \
  -H 'Content-Type: application/json' \
  -d '{
        "order": {
          "orderId": "ORD-1001",
          "customerEmail": "budi@mail.com",
          "productId": "SKU-BOOK-01",
          "quantity": 2,
          "totalAmount": 150000
        }
      }'
```

Respons akan berisi variabel akhir, termasuk `status: "CONFIRMED"` dan `trackingCode`.
Swagger UI tersedia di `http://localhost:8080/q/swagger-ui`.
