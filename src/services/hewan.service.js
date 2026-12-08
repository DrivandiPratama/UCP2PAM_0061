const { db } = require('../models');

class HewanService {
  static async create(payload, userId) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create({
        ...payload,
        user_id: userId
      }, { transaction: t });

      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll(userId) {
    return await db.Hewan.findAll({
      where: { user_id: userId },
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, userId, transaction = null) {
    const hewan = await db.Hewan.findOne({
      where: { id, user_id: userId },
      transaction
    });

    if (!hewan) throw new Error('Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload, userId) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, userId, t);

      const updatedHewan = await hewan.update(payload, {
        transaction: t
      });

      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id, userId) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, userId, t);
      await hewan.destroy({ transaction: t });

      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;
