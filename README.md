# Project Name
Campaign Discount Service
## Full Name
Tanatip Tangjitjaroen

### Example Body
curl --location 'http://localhost:8080/api/discount/calculate' \
--header 'Content-Type: application/json' \
--data '{
    "productOrderItems": [
        {
            "name": "T-Shirt",
            "category": "CLOTHING",
            "price": 350,
            "quantity": 1
        },
        {
            "name": "Hoodie",
            "category": "CLOTHING",
            "price": 700,
            "quantity": 1
        },
        {
            "name": "Watch",
            "category": "ELECTRONICS",
            "price": 850,
            "quantity": 1
        }
    ],
    "campaigns": [
        {
            "campaignCategory": "COUPON",
            "couponType": "FIXED_AMOUNT",
            "amount": 100
        },
        {
            "campaignCategory": "ON_TOP",
            "couponType": "PERCENTAGE",
            "category": "CLOTHING",
            "percentage": 15
        },
        {
            "campaignCategory": "SEASONAL",
            "couponType": "SPECIAL",
            "everyX": 300,
            "discountY": 40
        }
    ]
}'

### Example Response
{
    "total": 1442.5
}
