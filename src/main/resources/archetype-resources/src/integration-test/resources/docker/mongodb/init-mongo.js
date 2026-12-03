db.createUser(
  {
    user: "mongouser",
    pwd: "password",
    roles: [
      {
        role: "readWrite",
        db: "camelbee"
      }
    ]
  }
);
db.createCollection("order_events", { capped: true, size: 100000 } );
db.createCollection("order_event_results");
db.createCollection("purchases");
