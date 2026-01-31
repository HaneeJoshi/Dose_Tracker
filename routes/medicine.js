const express = require("express");
const router = express.Router();
const mongoose = require("mongoose"); // 🔥 REQUIRED
const Medicine = require("../models/Medicine");
const auth = require("../middleware/auth");


// ================= ADD MEDICINE =================
router.post("/", auth, async (req, res) => {
  try {
    console.log("================================");
    console.log("👉 ADD MEDICINE API HIT");
    console.log("👉 USER ID:", req.user.id);
    console.log("👉 BODY RECEIVED:", req.body);
    console.log("================================");

    const medicine = new Medicine({
      user: req.user.id,
      name: req.body.name,
      type: req.body.type,
      times: req.body.times,
      days: req.body.days,
      dose: req.body.dose,
      total: req.body.total
    });

    await medicine.save();

    console.log("✅ MEDICINE SAVED IN DB:", medicine);

    res.status(201).json(medicine);
  } catch (err) {
    console.error("❌ ADD MEDICINE ERROR:", err);
    res.status(500).json({ msg: "Failed to add medicine" });
  }
});



// ================= GET ALL MEDICINES =================
router.get("/", auth, async (req, res) => {
  try {
    const medicines = await Medicine.find({ user: req.user.id })
      .sort({ createdAt: -1 });

    res.json(medicines);
  } catch (err) {
    res.status(500).json({ msg: "Failed to fetch medicines" });
  }
});


// ================= GET MEDICINES BY DAY =================
router.get("/day/:day", auth, async (req, res) => {
  try {
    const day = req.params.day;

    const medicines = await Medicine.find({
      user: req.user.id,
      days: day
    });

    res.json(medicines);
  } catch (err) {
    res.status(500).json({ msg: "Failed to filter medicines" });
  }
});


// ================= DELETE MEDICINE =================
router.delete("/:id", auth, async (req, res) => {
  const id = req.params.id.trim();

  if (!mongoose.Types.ObjectId.isValid(id)) {
    return res.status(400).json({ msg: "Invalid medicine ID" });
  }

  const medicine = await Medicine.findOneAndDelete({
    _id: id,
    user: req.user.id
  });

  if (!medicine) {
    return res.status(404).json({ msg: "Medicine not found" });
  }

  res.json({ msg: "Medicine deleted successfully" });
});

router.put("/taken/:id", auth, async (req, res) => {
  const medicine = await Medicine.findOne({
    _id: req.params.id,
    user: req.user.id
  });

  if (!medicine) return res.status(404).json({ msg: "Not found" });

  if (medicine.total > 0) medicine.total -= 1;

  await medicine.save();
  res.json(medicine);
});



module.exports = router;
