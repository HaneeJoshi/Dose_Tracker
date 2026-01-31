require("dotenv").config();
const express = require("express");
const cors = require("cors");

const connectDB = require("./config/db");

const app = express();
connectDB();

// Middleware
app.use(cors());
app.use(express.json());

// Routes
app.use("/api/auth", require("./routes/auth"));
app.use("/api/medicine", require("./routes/medicine"));
app.use("/uploads", express.static("uploads"));
app.use("/api/documents", require("./routes/document"));



app.get("/", (req, res) => res.send("Backend working!"));

const PORT = process.env.PORT || 5001;
app.listen(PORT, () => console.log("Server started on port", PORT));
