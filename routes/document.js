const express = require("express");
const router = express.Router();
const mongoose = require("mongoose");
const multer = require("multer");
const path = require("path");
const Document = require("../models/Document");
const auth = require("../middleware/auth");

// ================= MULTER SETUP =================
const storage = multer.diskStorage({
  destination: "uploads/",
  filename: (req, file, cb) => {
    cb(null, Date.now() + path.extname(file.originalname));
  }
});

const upload = multer({ storage });


// ================= ADD DOCUMENT =================
router.post("/", auth, upload.single("file"), async (req, res) => {
  try {
    const document = new Document({
      user: req.user.id,
      name: req.body.name,
      fileUrl: req.file.path
    });

    await document.save();
    res.status(201).json(document);
  } catch (err) {
    console.error("❌ ADD DOCUMENT ERROR:", err);
    res.status(500).json({ msg: "Failed to add document" });
  }
});


// ================= GET ALL DOCUMENTS =================
router.get("/", auth, async (req, res) => {
  try {
    const documents = await Document.find({ user: req.user.id })
      .sort({ createdAt: -1 });

    res.json(documents);
  } catch (err) {
    res.status(500).json({ msg: "Failed to fetch documents" });
  }
});


// ================= DELETE DOCUMENT =================
router.delete("/:id", auth, async (req, res) => {
  const id = req.params.id.trim();

  if (!mongoose.Types.ObjectId.isValid(id)) {
    return res.status(400).json({ msg: "Invalid document ID" });
  }

  const document = await Document.findOneAndDelete({
    _id: id,
    user: req.user.id
  });

  if (!document) {
    return res.status(404).json({ msg: "Document not found" });
  }

  res.json({ msg: "Document deleted successfully" });
});

module.exports = router;
