import { useState, useEffect } from 'react';
import axios from 'axios';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
} from 'chart.js';
import { Line } from 'react-chartjs-2';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend
);

function App() {
  const [stocks, setStocks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedSymbol, setSelectedSymbol] = useState('THYAO');
  const [historyData, setHistoryData] = useState([]);
  const [smaValue, setSmaValue] = useState(null);

  // Cüzdan, Portföy ve YENİ: Arama Filtresi
  const [balance, setBalance] = useState(100000.00); 
  const [portfolio, setPortfolio] = useState({}); 
  const [searchTerm, setSearchTerm] = useState(''); // Arama kutusu için state

  // Takip edilen hisse sayısını artırdık ki filtreleme işe yarasın!
  const symbols = ['THYAO', 'EREGL', 'ASELS', 'GARAN', 'TUPRS', 'BIMAS', 'KCHOL'];

  const fetchAllStocks = async () => {
    try {
      const requests = symbols.map(symbol => 
        axios.get(`http://localhost:8080/api/bist/price?symbol=${symbol}`)
      );
      const responses = await Promise.all(requests);
      const validStocks = responses.map(res => res.data).filter(data => data && data.symbol);
      setStocks(validStocks);
      setLoading(false);
    } catch (error) {
      console.error("Fiyatlar güncellenirken hata:", error);
      setLoading(false);
    }
  };

  const fetchStockDataAndAnalysis = async (symbol) => {
    try {
      const historyRes = await axios.get(`http://localhost:8080/api/bist/history?symbol=${symbol}`);
      const smaRes = await axios.get(`http://localhost:8080/api/analysis/sma?symbol=${symbol}&period=5`);
      
      if (Array.isArray(historyRes.data)) {
        setHistoryData(historyRes.data.reverse());
      } else {
        setHistoryData([]);
      }

      const match = smaRes.data.match(/SMA\): ([\d.]+) TRY/);
      if (match && match[1]) {
        setSmaValue(parseFloat(match[1]));
      } else {
        setSmaValue(null);
      }
    } catch (error) {
      console.error("Veriler çekilemedi:", error);
    }
  };

  useEffect(() => {
    fetchAllStocks();
    const timer = setInterval(fetchAllStocks, 10000);
    return () => clearInterval(timer);
  }, []);

  useEffect(() => {
    fetchStockDataAndAnalysis(selectedSymbol);
    const historyTimer = setInterval(() => fetchStockDataAndAnalysis(selectedSymbol), 10000);
    return () => clearInterval(historyTimer);
  }, [selectedSymbol]);

  const handleBuy = (symbol, price, event) => {
    event.stopPropagation(); 
    if (balance >= price) {
      setBalance(prev => prev - price);
      setPortfolio(prev => {
        const current = prev[symbol] || { quantity: 0, avgPrice: 0 };
        const newQuantity = current.quantity + 1;
        const newAvgPrice = ((current.quantity * current.avgPrice) + price) / newQuantity;
        return { ...prev, [symbol]: { quantity: newQuantity, avgPrice: newAvgPrice } };
      });
    } else {
      alert("⚠️ Yetersiz bakiye!");
    }
  };

  const handleSell = (symbol, price, event) => {
    event.stopPropagation(); 
    if (portfolio[symbol] && portfolio[symbol].quantity > 0) {
      setBalance(prev => prev + price);
      setPortfolio(prev => {
        const current = prev[symbol];
        const newQuantity = current.quantity - 1;
        if (newQuantity === 0) {
          const newPortfolio = { ...prev };
          delete newPortfolio[symbol];
          return newPortfolio;
        }
        return { ...prev, [symbol]: { quantity: newQuantity, avgPrice: current.avgPrice } };
      });
    } else {
      alert("⚠️ Elinizde bu hisseden bulunmuyor!");
    }
  };

  // YENİ: Arama kutusuna yazılanlara göre hisseleri filtreleyen zeka
  const filteredStocks = stocks.filter(stock => 
    stock.symbol.toLowerCase().includes(searchTerm.toLowerCase()) || 
    stock.longName.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const chartData = {
    labels: historyData.map(item => item.recordDate ? new Date(item.recordDate).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) : ''),
    datasets: [
      {
        label: `${selectedSymbol} Anlık Fiyat`,
        data: historyData.map(item => item.price || 0),
        borderColor: '#00d084',
        backgroundColor: 'rgba(0, 208, 132, 0.05)',
        tension: 0.4, // Çizgileri daha yumuşak ve kavisli (modern) yapar
        borderWidth: 3,
        fill: true // Altını hafif renklendirir
      },
      {
        label: `SMA (5)`,
        data: historyData.map(() => smaValue || 0),
        borderColor: '#ff9f43', borderDash: [5, 5], pointRadius: 0, borderWidth: 2, fill: false
      }
    ],
  };

  const chartOptions = { 
    responsive: true, 
    maintainAspectRatio: false,
    plugins: { legend: { position: 'top', labels: { color: '#ccc' } } }, 
    scales: { 
      x: { grid: { color: 'rgba(255,255,255,0.03)' }, ticks: { color: '#777' } }, 
      y: { grid: { color: 'rgba(255,255,255,0.03)' }, ticks: { color: '#777' } } 
    } 
  };

  if (loading) return <div style={{ display:'flex', justifyContent:'center', alignItems:'center', height:'100vh', backgroundColor:'#0a0a0a', color:'#00d084', fontSize:'20px' }}>Uygulama Başlatılıyor...</div>;

  return (
    <div style={{ padding: '30px 50px', backgroundColor: '#0a0a0a', color: '#eaeaea', minHeight: '100vh', fontFamily: "'Inter', sans-serif" }}>
      
      {/* ÜST MENÜ VE CÜZDAN */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '40px' }}>
        <div>
          <h1 style={{ color: '#fff', margin: 0, fontSize: '32px', fontWeight: '800', letterSpacing: '-1px' }}>
            Finans<span style={{ color: '#00d084' }}>Analiz</span>
          </h1>
          <p style={{ color: '#666', margin: '5px 0 0 0', fontSize: '14px' }}>Finansal Analiz ve İşlem Terminali</p>
        </div>
        
        <div style={{ display: 'flex', gap: '20px', alignItems: 'center' }}>
          <div style={{ background: '#121212', padding: '12px 24px', borderRadius: '50px', border: '1px solid rgba(255,255,255,0.05)', boxShadow: '0 4px 20px rgba(0,0,0,0.2)' }}>
            <span style={{ color: '#888', fontSize: '13px', marginRight: '10px' }}>KULLANILABİLİR BAKİYE</span>
            <span style={{ color: '#fff', fontSize: '22px', fontWeight: '700' }}>{balance.toLocaleString('tr-TR', { minimumFractionDigits: 2 })} <span style={{color: '#00d084'}}>₺</span></span>
          </div>
        </div>
      </div>

      {/* ARAMA ÇUBUĞU (YENİ) */}
      <div style={{ marginBottom: '30px' }}>
        <input 
          type="text" 
          placeholder="🔍 Hisse ara (Örn: THYAO, Ereğli, Aselsan...)" 
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          style={{
            width: '100%', padding: '18px 25px', borderRadius: '16px',
            background: '#121212', border: '1px solid rgba(255,255,255,0.05)', 
            color: '#fff', fontSize: '16px', outline: 'none',
            boxShadow: '0 4px 20px rgba(0,0,0,0.1)'
          }}
        />
      </div>
      
      {/* HİSSE KARTLARI (YUMUŞAK TASARIM) */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '24px', marginBottom: '50px' }}>
        {filteredStocks.map((stock, index) => {
          const cleanSymbol = stock.symbol.split('.')[0];
          const isSelected = cleanSymbol === selectedSymbol;
          
          return (
            <div 
              key={index} 
              onClick={() => setSelectedSymbol(cleanSymbol)}
              style={{ 
                background: isSelected ? 'linear-gradient(145deg, #161616 0%, #1a1a1a 100%)' : '#121212', 
                padding: '24px', 
                borderRadius: '20px', 
                border: isSelected ? '1px solid #00d084' : '1px solid rgba(255,255,255,0.03)',
                cursor: 'pointer', 
                boxShadow: isSelected ? '0 8px 32px rgba(0, 208, 132, 0.1)' : '0 4px 20px rgba(0, 0, 0, 0.1)',
                transition: 'all 0.3s ease'
              }}
            >
              <h2 style={{ fontSize: '22px', margin: 0, color: '#fff' }}>{cleanSymbol}</h2>
              <p style={{ color: '#777', fontSize: '13px', marginBottom: '20px', height: '35px', overflow: 'hidden' }}>{stock.longName}</p>
              
              <p style={{ color: '#fff', fontSize: '32px', fontWeight: '800', margin: '0 0 20px 0' }}>
                {stock.currentPrice.toFixed(2)} <span style={{ fontSize: '16px', color: '#666', fontWeight: 'normal' }}>{stock.currency}</span>
              </p>
              
              <div style={{ display: 'flex', gap: '12px' }}>
                <button 
                  onClick={(e) => handleBuy(cleanSymbol, stock.currentPrice, e)}
                  style={{ flex: 1, padding: '12px', background: 'rgba(0, 208, 132, 0.1)', color: '#00d084', border: '1px solid rgba(0, 208, 132, 0.2)', borderRadius: '12px', fontWeight: '600', cursor: 'pointer', transition: 'all 0.2s' }}>
                  Al
                </button>
                <button 
                  onClick={(e) => handleSell(cleanSymbol, stock.currentPrice, e)}
                  style={{ flex: 1, padding: '12px', background: 'rgba(255, 71, 87, 0.1)', color: '#ff4757', border: '1px solid rgba(255, 71, 87, 0.2)', borderRadius: '12px', fontWeight: '600', cursor: 'pointer', transition: 'all 0.2s' }}>
                  Sat
                </button>
              </div>
            </div>
          );
        })}
        {filteredStocks.length === 0 && (
          <p style={{ color: '#666', gridColumn: '1 / -1', textAlign: 'center', padding: '20px' }}>Aramanıza uygun hisse bulunamadı.</p>
        )}
      </div>

      {/* GRAFİK VE PORTFÖY ALANI (YAN YANA MODERN YERLEŞİM) */}
      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '30px', marginBottom: '40px' }}>
        
        {/* SOL: GRAFİK */}
        <div style={{ background: '#121212', padding: '30px', borderRadius: '24px', border: '1px solid rgba(255,255,255,0.03)', boxShadow: '0 8px 32px rgba(0,0,0,0.1)' }}>
          <h2 style={{ color: '#fff', marginTop: 0, marginBottom: '20px', fontSize: '20px' }}>{selectedSymbol} Trend Analizi</h2>
          <div style={{ height: '350px', position: 'relative' }}>
            {historyData.length > 0 ? <Line data={chartData} options={chartOptions} /> : <p style={{ color: '#555' }}>Veri bekleniyor...</p>}
          </div>
        </div>

        {/* SAĞ: ZEKİ SİNYAL VE PORTFÖY ÖZETİ */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '30px' }}>
          
          {/* SİNYAL KUTUSU */}
          <div style={{ background: '#121212', padding: '30px', borderRadius: '24px', border: '1px solid rgba(255,255,255,0.03)', display: 'flex', flexDirection: 'column', justifyContent: 'center', alignItems: 'center', textAlign: 'center', boxShadow: '0 8px 32px rgba(0,0,0,0.1)' }}>
            <h3 style={{ color: '#777', margin: '0 0 10px 0', fontSize: '14px', letterSpacing: '1px' }}>SMA (5) GÖSTERGESİ</h3>
            <div style={{ fontSize: '32px', fontWeight: '800', color: '#fff', marginBottom: '15px' }}>
              {smaValue ? `${smaValue.toFixed(2)} ₺` : '...'}
            </div>
            
            {stocks.find(s => s.symbol.startsWith(selectedSymbol)) && smaValue ? (() => {
              const currentPrice = stocks.find(s => s.symbol.startsWith(selectedSymbol)).currentPrice;
              const diff = currentPrice - smaValue;
              if (diff < -0.5) return <div style={{ color: '#00d084', background: 'rgba(0, 208, 132, 0.1)', padding: '10px 20px', borderRadius: '12px', fontWeight: '600' }}>🟢 ALIM BÖLGESİ</div>;
              else if (diff > 0.5) return <div style={{ color: '#ff4757', background: 'rgba(255, 71, 87, 0.1)', padding: '10px 20px', borderRadius: '12px', fontWeight: '600' }}>🔴 SATIŞ BÖLGESİ</div>;
              else return <div style={{ color: '#f1c40f', background: 'rgba(241, 196, 15, 0.1)', padding: '10px 20px', borderRadius: '12px', fontWeight: '600' }}>🟡 NÖTR</div>;
            })() : <p style={{color:'#555'}}>Hesaplanıyor...</p>}
          </div>

          {/* MİNİ PORTFÖY */}
          <div style={{ background: '#121212', padding: '30px', borderRadius: '24px', border: '1px solid rgba(255,255,255,0.03)', flexGrow: 1, boxShadow: '0 8px 32px rgba(0,0,0,0.1)' }}>
            <h2 style={{ color: '#fff', marginTop: 0, marginBottom: '20px', fontSize: '18px' }}>Varlıklarım</h2>
            {Object.keys(portfolio).length === 0 ? (
              <p style={{ color: '#555', fontSize: '14px' }}>Cüzdanınızda henüz hisse senedi bulunmuyor.</p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
                {Object.keys(portfolio).map((sym) => {
                  const stockData = stocks.find(s => s.symbol.startsWith(sym));
                  const currentPrice = stockData ? stockData.currentPrice : portfolio[sym].avgPrice;
                  const profitLoss = (portfolio[sym].quantity * currentPrice) - (portfolio[sym].quantity * portfolio[sym].avgPrice);
                  const isProfit = profitLoss >= 0;

                  return (
                    <div key={sym} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingBottom: '15px', borderBottom: '1px solid rgba(255,255,255,0.03)' }}>
                      <div>
                        <div style={{ fontWeight: 'bold', color: '#fff' }}>{sym}</div>
                        <div style={{ fontSize: '12px', color: '#777' }}>{portfolio[sym].quantity} Adet</div>
                      </div>
                      <div style={{ textAlign: 'right', color: isProfit ? '#00d084' : '#ff4757', fontWeight: '600' }}>
                        {isProfit ? '+' : ''}{profitLoss.toFixed(2)} ₺
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>

        </div>
      </div>

    </div>
  );
}

export default App;