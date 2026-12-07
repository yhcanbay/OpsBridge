import { useEffect, useRef, useState } from 'react'
import { CAPABILITY_LABELS, EMPTY_PROJECT } from '../../constants/projectProfile.js'
import GitHubConnectionSelector from './GitHubConnectionSelector.jsx'

function ProjectForm({ project, onSave, onClose, canEditConnections = true }) {
    const dialog = useRef(null)
    const [values, setValues] = useState(() => ({ ...EMPTY_PROJECT, ...project }))
    const [error, setError] = useState('')
    const [fieldErrors, setFieldErrors] = useState({})
    const [isSaving, setIsSaving] = useState(false)
    const [isConnectionBusy, setIsConnectionBusy] = useState(false)
    const [isEditingConnection, setIsEditingConnection] = useState(false)
    const savePending = useRef(false)
    const isBusy = isSaving || isConnectionBusy

    useEffect(() => {
        const element = dialog.current
        const opener = document.activeElement
        element.showModal()
        return () => {
            element.close()
            if (opener instanceof HTMLElement && opener.isConnected) {
                opener.focus({ preventScroll: true })
            }
        }
    }, [])

    useEffect(() => {
        if (!isSaving && Object.keys(fieldErrors).length > 0) {
            dialog.current.querySelector('[aria-invalid="true"]')?.focus()
        }
    }, [fieldErrors, isSaving])

    function handleChange(event) {
        const { name, value, type, checked } = event.target
        let fieldValue = value

        if (type === 'checkbox') {
            fieldValue = checked
        }

        setValues((currentValues) => ({ ...currentValues, [name]: fieldValue }))
    }

    function handleCapabilityChange(event) {
        const { value, checked } = event.target

        setValues((currentValues) => {
            let capabilities

            if (checked) {
                capabilities = [...currentValues.capabilities, value]
            } else {
                capabilities = currentValues.capabilities.filter(
                    (capability) => capability !== value
                )
            }

            return { ...currentValues, capabilities }
        })
    }

    function handleCancel(event) {
        event.preventDefault()

        if (!isBusy) {
            onClose()
        }
    }

    async function handleSubmit(event) {
        event.preventDefault()

        if (savePending.current || isConnectionBusy || isEditingConnection) {
            return
        }
        savePending.current = true
        setIsSaving(true)
        setError('')
        setFieldErrors({})

        try {
            const projectRequest = {
                name: values.name,
                repositoryUrl: values.repositoryUrl,
                githubConnectionId: values.githubConnectionId,
                environment: values.environment,
                jenkinsBaseUrlRef: values.jenkinsBaseUrlRef,
                jenkinsJobPath: values.jenkinsJobPath,
                containerLabelSelector: values.containerLabelSelector,
                healthUrl: values.healthUrl,
                capabilities: values.capabilities,
                enabled: values.enabled
            }
            await onSave(projectRequest)
        } catch (failure) {
            setError(failure.message)
            setFieldErrors(failure.fields ?? {})
        } finally {
            savePending.current = false
            setIsSaving(false)
        }
    }

    function handleConnectionChange(connectionId) {
        setValues((currentValues) => ({ ...currentValues, githubConnectionId: connectionId }))
    }

    return (
        <dialog
            ref={dialog}
            className="project-dialog"
            aria-labelledby="form-title"
            onCancel={handleCancel}
        >
            <form onSubmit={handleSubmit}>
                <header className="dialog-header">
                    <div>
                        <h2 id="form-title">{project ? 'Profili düzenle' : 'Yeni proje ekle'}</h2>
                    </div>
                    <button
                        type="button"
                        className="icon-button"
                        aria-label="Formu kapat"
                        disabled={isBusy}
                        onClick={onClose}
                    >
                        ×
                    </button>
                </header>
                <div className="dialog-content">
                    {error && (
                        <p className="notice error" role="alert">
                            {error}
                        </p>
                    )}
                    <fieldset className="project-fields" disabled={isSaving}>
                        <h3>Proje bilgileri</h3>
                        <div className="form-grid">
                            <label className="field">
                                <span>
                                    Proje adı<span className="required"> *</span>
                                </span>
                                <input
                                    name="name"
                                    value={values.name ?? ''}
                                    onChange={handleChange}
                                    required
                                    maxLength={80}
                                    placeholder="Örn. Personal_Task_App"
                                    aria-invalid={Boolean(fieldErrors.name)}
                                    aria-describedby={fieldErrors.name ? 'name-hint' : undefined}
                                />
                                {fieldErrors.name && (
                                    <small
                                        id="name-hint"
                                        className={fieldErrors.name ? 'field-error' : 'muted'}
                                    >
                                        {fieldErrors.name}
                                    </small>
                                )}
                            </label>
                            <label className="field">
                                <span>
                                    Ortam<span className="required"> *</span>
                                </span>
                                <input
                                    name="environment"
                                    value={values.environment ?? ''}
                                    onChange={handleChange}
                                    required
                                    maxLength={30}
                                    pattern={'[a-z][a-z0-9_\\-]{0,29}'}
                                    aria-invalid={Boolean(fieldErrors.environment)}
                                    aria-describedby="environment-hint"
                                />
                                <small
                                    id="environment-hint"
                                    className={fieldErrors.environment ? 'field-error' : 'muted'}
                                >
                                    {fieldErrors.environment || 'Örn. local, staging, production'}
                                </small>
                            </label>
                            <div className="span-2">
                                <label className="field">
                                    <span>
                                        Repository URL<span className="required"> *</span>
                                    </span>
                                    <input
                                        name="repositoryUrl"
                                        readOnly={!canEditConnections}
                                        value={values.repositoryUrl ?? ''}
                                        onChange={handleChange}
                                        type="url"
                                        required
                                        maxLength={500}
                                        placeholder="https://github.com/…"
                                        aria-invalid={Boolean(fieldErrors.repositoryUrl)}
                                        aria-describedby={
                                            fieldErrors.repositoryUrl
                                                ? 'repositoryUrl-hint'
                                                : undefined
                                        }
                                    />
                                    {fieldErrors.repositoryUrl && (
                                        <small
                                            id="repositoryUrl-hint"
                                            className={
                                                fieldErrors.repositoryUrl ? 'field-error' : 'muted'
                                            }
                                        >
                                            {fieldErrors.repositoryUrl}
                                        </small>
                                    )}
                                </label>
                            </div>
                        </div>
                        {canEditConnections && (
                            <GitHubConnectionSelector
                                connectionId={values.githubConnectionId}
                                onChange={handleConnectionChange}
                                onBusyChange={setIsConnectionBusy}
                                onEditingChange={setIsEditingConnection}
                                fieldError={fieldErrors.githubConnectionId}
                                disabled={isSaving}
                            />
                        )}
                        <h3 className="form-section-heading">
                            İzleme ayarları <span className="muted optional">İsteğe bağlı</span>
                        </h3>
                        {!canEditConnections && (
                            <p className="muted small">
                                Depo ve bağlantı adreslerini, ayrıca GitHub hesabını yönetici
                                değiştirir.
                            </p>
                        )}
                        <div className="form-grid">
                            <label className="field">
                                <span>Jenkins URL / referansı</span>
                                <input
                                    name="jenkinsBaseUrlRef"
                                    readOnly={!canEditConnections}
                                    aria-label="Jenkins URL / referansı"
                                    value={values.jenkinsBaseUrlRef ?? ''}
                                    onChange={handleChange}
                                    maxLength={100}
                                    placeholder="http://localhost:8081"
                                    aria-invalid={Boolean(fieldErrors.jenkinsBaseUrlRef)}
                                    aria-describedby="jenkinsBaseUrlRef-hint"
                                />
                                <small
                                    id="jenkinsBaseUrlRef-hint"
                                    className={
                                        fieldErrors.jenkinsBaseUrlRef ? 'field-error' : 'muted'
                                    }
                                >
                                    {fieldErrors.jenkinsBaseUrlRef ||
                                        'Jenkins ana adresi veya local-jenkins referansı. Token veya parola yazmayın.'}
                                </small>
                            </label>
                            <label className="field">
                                <span>Jenkins job yolu</span>
                                <input
                                    name="jenkinsJobPath"
                                    aria-label="Jenkins job yolu"
                                    value={values.jenkinsJobPath ?? ''}
                                    onChange={handleChange}
                                    maxLength={200}
                                    placeholder="folder/job-name"
                                    aria-invalid={Boolean(fieldErrors.jenkinsJobPath)}
                                    aria-describedby="jenkinsJobPath-hint"
                                />
                                <small
                                    id="jenkinsJobPath-hint"
                                    className={fieldErrors.jenkinsJobPath ? 'field-error' : 'muted'}
                                >
                                    {fieldErrors.jenkinsJobPath ||
                                        'Job adı veya klasör/job-adı. Sonuna /api/json eklemeyin.'}
                                </small>
                            </label>
                            <div className="span-2">
                                <label className="field">
                                    <span>Container label seçicisi</span>
                                    <input
                                        name="containerLabelSelector"
                                        value={values.containerLabelSelector ?? ''}
                                        onChange={handleChange}
                                        maxLength={250}
                                        placeholder="com.docker.compose.project=proje-adi"
                                        aria-invalid={Boolean(fieldErrors.containerLabelSelector)}
                                        aria-describedby="containerLabelSelector-hint"
                                    />
                                    <small
                                        id="containerLabelSelector-hint"
                                        className={
                                            fieldErrors.containerLabelSelector
                                                ? 'field-error'
                                                : 'muted'
                                        }
                                    >
                                        {fieldErrors.containerLabelSelector ||
                                            'Örnek: com.docker.compose.project=personal_task_app'}
                                    </small>
                                </label>
                            </div>
                            <div className="span-2">
                                <label className="field">
                                    <span>HTTP health URL</span>
                                    <input
                                        name="healthUrl"
                                        readOnly={!canEditConnections}
                                        value={values.healthUrl ?? ''}
                                        onChange={handleChange}
                                        type="url"
                                        maxLength={500}
                                        placeholder="http://localhost:8080/actuator/health"
                                        aria-invalid={Boolean(fieldErrors.healthUrl)}
                                        aria-describedby={
                                            fieldErrors.healthUrl ? 'healthUrl-hint' : undefined
                                        }
                                    />
                                    {fieldErrors.healthUrl && (
                                        <small
                                            id="healthUrl-hint"
                                            className={
                                                fieldErrors.healthUrl ? 'field-error' : 'muted'
                                            }
                                        >
                                            {fieldErrors.healthUrl}
                                        </small>
                                    )}
                                </label>
                            </div>
                        </div>
                        <fieldset className="profile-capabilities">
                            <legend>Yetenekler ve aktiflik</legend>
                            <div className="capability-options">
                                {Object.entries(CAPABILITY_LABELS).map(([key, label]) => (
                                    <label className="check-label" key={key}>
                                        <input
                                            type="checkbox"
                                            checked={values.capabilities.includes(key)}
                                            value={key}
                                            onChange={handleCapabilityChange}
                                        />
                                        {label}
                                    </label>
                                ))}
                            </div>
                            <label className="check-label enabled-check">
                                <input
                                    type="checkbox"
                                    name="enabled"
                                    checked={values.enabled}
                                    onChange={handleChange}
                                />
                                Proje aktif
                            </label>
                        </fieldset>
                    </fieldset>
                </div>
                <footer className="dialog-footer">
                    <button
                        type="button"
                        className="button secondary"
                        disabled={isBusy}
                        onClick={onClose}
                    >
                        Vazgeç
                    </button>
                    <button
                        type="submit"
                        className="button primary"
                        disabled={isBusy || isEditingConnection}
                    >
                        {isSaving ? 'Kaydediliyor…' : 'Profili kaydet'}
                    </button>
                </footer>
            </form>
        </dialog>
    )
}

export default ProjectForm
