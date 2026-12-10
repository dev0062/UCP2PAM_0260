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
  body('harga')
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom(val => Number(val) >= 10000).withMessage('Harga minimal Rp 10.000'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)')
    .custom((val) => {
      const inputDate = new Date(val);
      const today = new Date();
      today.setHours(23, 59, 59, 999);
      const minDate = new Date();
      minDate.setFullYear(minDate.getFullYear() - 25);
      minDate.setHours(0, 0, 0, 0);
      if (inputDate > today) {
        throw new Error('Tanggal lahir tidak boleh di masa depan');
      }
      if (inputDate < minDate) {
        throw new Error('Tanggal lahir maksimal 25 tahun terakhir');
      }
      return true;
    }),
];