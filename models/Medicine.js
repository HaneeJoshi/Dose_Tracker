const mongoose = require("mongoose");

const MedicineSchema = new mongoose.Schema(
  {
    user: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true
    },

    name: {
      type: String,
      required: true
    },

    type: {
      type: String, // Tablet, Capsule, Injection, Other
      required: true
    },

    times: {
      type: [String], // ["08:00", "14:00"]
      required: true
    },

    days: {
      type: [String], // ["Mon", "Wed"]
      required: true
    },

    dose: {
      type: Number,
      required: true
    },

    total: {
      type: Number,
      required: true
    }
  },
  { timestamps: true }
);

module.exports = mongoose.model("Medicine", MedicineSchema);
