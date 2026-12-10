const { body } = require('express-validator');

exports.createHewan = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi')
    .matches(/^[a-zA-Z0-9\s-]+$/).withMessage('Nama hewan hanya boleh berisi huruf, angka, spasi, dan tanda hubung (-)')
    .custom(val => /[a-zA-Z0-9]/.test(val)).withMessage('Nama hewan harus mengandung huruf atau angka'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi')
    .matches(/^[a-zA-Z0-9\s-]+$/).withMessage('Jenis hewan hanya boleh berisi huruf, angka, spasi, dan tanda hubung (-)'),
  body('harga').isNumeric().withMessage('Harga harus berupa angka').custom(val => Number(val) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir').optional({ nullable: true, checkFalsy: true }).isDate().withMessage('Format tanggal salah (YYYY-MM-DD)'),
];