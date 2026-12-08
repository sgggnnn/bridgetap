module.exports = async function handler(req, res) {
  const {handler} = await import('../web/publish.js');
  return handler(req, res);
};
