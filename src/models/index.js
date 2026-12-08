const sequelize = require('../config/database');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

const db = {};
db.sequelize = sequelize;
db.Account = Account;
db.Hewan = Hewan;

Account.hasMany(Hewan, {
  foreignKey: 'user_id',
  as: 'hewans'
});

Hewan.belongsTo(Account, {
  foreignKey: 'user_id',
  as: 'account'
});

const connectDB = async () => {
  try {
    await sequelize.authenticate();
    console.log('Database Connected...');

    await sequelize.sync();
    console.log('Database Synchronized!');
  } catch (error) {
    console.error('Connection Error:', error.message);
    throw error;
  }
};

module.exports = { db, connectDB };