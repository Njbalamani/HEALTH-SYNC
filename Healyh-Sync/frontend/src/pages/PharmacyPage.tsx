import { CrudPage, statusColumn, type CrudPageConfig } from '../components/CrudPage';
import { mockInventory } from '../services/mockData';
import type { InventoryItem, TableColumn } from '../types';

const columns: TableColumn<InventoryItem>[] = [
  {
    key: 'name',
    header: 'Item',
    sortable: true,
    render: (row) => (
      <div className="cell-primary">
        <strong>{row.name}</strong>
        <small>{row.sku}</small>
      </div>
    )
  },
  { key: 'category', header: 'Category', sortable: true },
  { key: 'quantity', header: 'On hand', sortable: true, align: 'right', render: (row) => `${row.quantity} ${row.unit}` },
  { key: 'reorderLevel', header: 'Reorder at', sortable: true, align: 'right' },
  { key: 'expiryDate', header: 'Expiry', sortable: true },
  statusColumn<InventoryItem>('status')
];

const config: CrudPageConfig<InventoryItem> = {
  title: 'Pharmacy',
  description: 'Track stock levels, replenishment thresholds, and expiry dates across the formulary.',
  endpoint: '/pharmacy/inventory',
  entityName: 'Inventory Items',
  singularName: 'Item',
  fallback: mockInventory,
  columns,
  fields: [
    { key: 'name', label: 'Item name', required: true },
    { key: 'category', label: 'Category', type: 'select', options: ['Consumables', 'Surgical', 'Wound Care', 'Devices', 'Fluids', 'PPE'], required: true },
    { key: 'sku', label: 'SKU', required: true },
    { key: 'quantity', label: 'Quantity on hand', type: 'number', min: 0, required: true },
    { key: 'unit', label: 'Unit', type: 'select', options: ['units', 'boxes', 'packs', 'cases'], required: true },
    { key: 'reorderLevel', label: 'Reorder level', type: 'number', min: 0, required: true },
    { key: 'expiryDate', label: 'Expiry date', type: 'date', required: true },
    { key: 'status', label: 'Stock status', type: 'select', options: ['In Stock', 'Low Stock', 'Critical'], required: true }
  ],
  searchKeys: ['name', 'sku', 'category'],
  statusKey: 'status',
  statusOptions: ['In Stock', 'Low Stock', 'Critical'],
  defaultValues: { status: 'In Stock', unit: 'units', quantity: 0, reorderLevel: 0 }
};

export default function PharmacyPage() {
  return <CrudPage config={config} />;
}
