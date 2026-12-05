import { useState } from 'react';
import {
  Button,
  Card,
  ConfirmDialog,
  EmptyState,
  ErrorAlert,
  Input,
  LoadingSpinner,
  Modal,
  SectionCard,
  Select,
  useToast,
} from '../components/ui';
import { PageHeader } from '../components/ui/PageHeader';
import type { NavItem } from '../config/navigation';

interface ModulePlaceholderPageProps {
  item: NavItem;
}

export function ModulePlaceholderPage({ item }: ModulePlaceholderPageProps) {
  const Icon = item.icon;
  const { showToast } = useToast();
  const [modalOpen, setModalOpen] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);

  return (
    <div className="space-y-6">
      <PageHeader
        title={item.label}
        description={item.description}
        breadcrumbs={[
          { label: 'Home', to: '/' },
          { label: item.label },
        ]}
        actions={
          <Button
            variant="outline"
            size="sm"
            onClick={() =>
              showToast(`${item.label} is a layout placeholder awaiting Step 4+ integration.`, 'info')
            }
          >
            Module Status
          </Button>
        }
      />

      <SectionCard
        title={`${item.label} Module`}
        subtitle="Layout placeholder — API integration and live data will be connected in upcoming steps."
      >
        <EmptyState
          icon={<Icon className="w-6 h-6" />}
          title={`${item.label} UI Ready`}
          description="This navigation route is wired into the responsive Blood Donor Finder layout. No mock data or fake statistics are displayed."
        />
      </SectionCard>

      {item.id === 'dashboard' && (
        <SectionCard
          title="Design System Component Showcase"
          subtitle="Interactive preview of reusable Step 3 UI components (no backend calls)."
        >
          <div className="space-y-6">
            <div className="flex flex-wrap gap-3">
              <Button variant="primary" onClick={() => showToast('Primary action clicked', 'success')}>
                Primary Action
              </Button>
              <Button variant="secondary" onClick={() => setModalOpen(true)}>
                Open Modal
              </Button>
              <Button variant="outline" onClick={() => setConfirmOpen(true)}>
                Open Confirm Dialog
              </Button>
              <Button variant="danger" onClick={() => showToast('Sample error toast', 'error')}>
                Error Toast
              </Button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <Input label="Sample Text Input" placeholder="Enter value..." />
              <Select
                label="Sample Blood Group Select"
                defaultValue=""
                placeholder="Select blood group"
                options={[
                  { label: 'O+', value: 'O+' },
                  { label: 'O-', value: 'O-' },
                  { label: 'A+', value: 'A+' },
                  { label: 'B+', value: 'B+' },
                ]}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <Card>
                <LoadingSpinner label="Reusable loading indicator" />
              </Card>
              <div className="flex items-center">
                <ErrorAlert
                  title="Reusable Error Banner"
                  message="Displays API or validation error messages cleanly."
                  onRetry={() => showToast('Retry callback triggered', 'info')}
                />
              </div>
            </div>
          </div>
        </SectionCard>
      )}

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title="Reusable Modal Dialog"
        subtitle="Keyboard Escape and close button supported"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setModalOpen(false)}>
              Close
            </Button>
            <Button
              variant="primary"
              size="sm"
              onClick={() => {
                setModalOpen(false);
                showToast('Modal action confirmed', 'success');
              }}
            >
              Done
            </Button>
          </>
        }
      >
        <p className="text-sm text-slate-600">
          This reusable modal component will power profile editing, match score breakdowns, and
          forms in upcoming steps.
        </p>
      </Modal>

      <ConfirmDialog
        open={confirmOpen}
        onClose={() => setConfirmOpen(false)}
        onConfirm={() => {
          setConfirmOpen(false);
          showToast('Confirmation dialog accepted', 'info');
        }}
        title="Confirm Action"
        message="This reusable confirmation dialog will be used for actions like cancelling blood requests or logging out."
        confirmLabel="Confirm"
      />
    </div>
  );
}
