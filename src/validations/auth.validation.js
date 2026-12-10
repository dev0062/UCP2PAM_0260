const { body } = require('express-validator');

exports.register = [
  body('username')
    .trim()
    .notEmpty().withMessage('Username wajib diisi')
    .isLength({ min: 3, max: 30 }).withMessage('Username minimal 3 dan maksimal 30 karakter')
    .custom((value) => {
      if (/\s/.test(value)) {
        throw new Error('Username tidak boleh mengandung spasi');
      }
      return true;
    })
    .matches(/^[a-zA-Z0-9_]+$/).withMessage('Username hanya boleh berisi huruf, angka, dan garis bawah (_)'),
  body('email').isEmail().withMessage('Format email salah').normalizeEmail(),
  body('password').isLength({ min: 8 }).withMessage('Password minimal 8 karakter'),
];