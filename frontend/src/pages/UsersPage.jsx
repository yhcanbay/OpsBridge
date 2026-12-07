import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth.js'
import { userService } from '../services/userService.js'

const newUser = { username: '', password: '', role: 'VIEWER' }

function UserRoleForm({ account, onSave }) {
    const [role, setRole] = useState(account.role)
    const [isSaving, setIsSaving] = useState(false)
    const [error, setError] = useState('')

    async function handleSubmit(event) {
        event.preventDefault()
        setIsSaving(true)
        setError('')
        try {
            await onSave(account.username, role)
        } catch (failure) {
            setError(failure.message)
        } finally {
            setIsSaving(false)
        }
    }

    return (
        <form className="user-role-form" onSubmit={handleSubmit}>
            <div className="form-grid">
                <label className="field">
                    <span>{account.username}</span>
                    <select
                        aria-label={`${account.username} rolü`}
                        value={role}
                        onChange={(event) => setRole(event.target.value)}
                        disabled={isSaving}
                    >
                        <option value="VIEWER">VIEWER</option>
                        <option value="OPERATOR">OPERATOR</option>
                        <option value="ADMIN">ADMIN</option>
                    </select>
                </label>
                <button
                    className="button secondary"
                    type="submit"
                    disabled={isSaving || role === account.role}
                >
                    {isSaving ? 'Kaydediliyor…' : 'Rolü kaydet'}
                </button>
            </div>
            {error && (
                <p className="notice error" role="alert">
                    {error}
                </p>
            )}
        </form>
    )
}

function UserManagement() {
    const { user, restoreSession } = useAuth()
    const [accounts, setAccounts] = useState([])
    const [loadAttempt, setLoadAttempt] = useState(0)
    const [isLoading, setIsLoading] = useState(true)
    const [loadError, setLoadError] = useState('')
    const [values, setValues] = useState(newUser)
    const [isCreating, setIsCreating] = useState(false)
    const [createError, setCreateError] = useState('')
    const [notice, setNotice] = useState('')

    useEffect(() => {
        const controller = new AbortController()

        async function loadAccounts() {
            try {
                const result = await userService.getAllUsers({ signal: controller.signal })
                if (!controller.signal.aborted) {
                    setAccounts(result)
                }
            } catch (failure) {
                if (!controller.signal.aborted) {
                    setLoadError(failure.message)
                }
            } finally {
                if (!controller.signal.aborted) {
                    setIsLoading(false)
                }
            }
        }

        loadAccounts()
        return () => controller.abort()
    }, [loadAttempt])

    function handleRetry() {
        setIsLoading(true)
        setLoadError('')
        setLoadAttempt((attempt) => attempt + 1)
    }

    function handleChange(event) {
        const { name, value } = event.target
        setValues((current) => ({ ...current, [name]: value }))
    }

    async function handleCreate(event) {
        event.preventDefault()
        setIsCreating(true)
        setCreateError('')
        setNotice('')
        try {
            const account = await userService.saveUser(values)
            setAccounts((current) => [...current, account])
            setValues(newUser)
            setNotice(`${account.username} kullanıcısı oluşturuldu.`)
        } catch (failure) {
            setCreateError(Object.values(failure.fields ?? {})[0] ?? failure.message)
        } finally {
            setIsCreating(false)
        }
    }

    async function handleSaveRole(username, role) {
        setNotice('')
        const savedAccount = await userService.updateUserRole(username, role)
        setAccounts((current) =>
            current.map((account) => (account.username === username ? savedAccount : account))
        )
        setNotice(`${username} kullanıcısının rolü ${savedAccount.role} olarak kaydedildi.`)
        if (username === user.username) {
            await restoreSession()
        }
    }

    return (
        <div className="workspace-content">
            <header className="page-heading">
                <h1>Kullanıcılar</h1>
            </header>
            {notice && (
                <p className="notice success" role="status">
                    {notice}
                </p>
            )}
            <section className="detail-section" aria-labelledby="new-user-heading">
                <h2 id="new-user-heading">Yeni kullanıcı</h2>
                <form onSubmit={handleCreate}>
                    <fieldset
                        className="form-grid user-create-fields"
                        disabled={isCreating || isLoading}
                    >
                        <label className="field">
                            <span>Kullanıcı adı</span>
                            <input
                                name="username"
                                autoComplete="off"
                                pattern="[a-z0-9][a-z0-9._\-]{2,63}"
                                required
                                value={values.username}
                                onChange={handleChange}
                            />
                            <small>3–64 küçük harf, rakam, nokta, kısa çizgi veya alt çizgi</small>
                        </label>
                        <label className="field">
                            <span>Parola</span>
                            <input
                                name="password"
                                type="password"
                                autoComplete="new-password"
                                minLength={12}
                                maxLength={72}
                                required
                                value={values.password}
                                onChange={handleChange}
                            />
                            <small>En az 12 karakter</small>
                        </label>
                        <label className="field">
                            <span>Rol</span>
                            <select name="role" value={values.role} onChange={handleChange}>
                                <option value="VIEWER">VIEWER</option>
                                <option value="OPERATOR">OPERATOR</option>
                                <option value="ADMIN">ADMIN</option>
                            </select>
                        </label>
                        <button className="button primary" type="submit">
                            {isCreating ? 'Oluşturuluyor…' : 'Kullanıcı oluştur'}
                        </button>
                    </fieldset>
                </form>
                {createError && (
                    <p className="notice error" role="alert">
                        {createError}
                    </p>
                )}
            </section>
            <section className="detail-section" aria-labelledby="user-list-heading">
                <h2 id="user-list-heading">Kayıtlı kullanıcılar</h2>
                {isLoading && <p role="status">Kullanıcılar yükleniyor…</p>}
                {loadError && (
                    <>
                        <p className="notice error" role="alert">
                            {loadError}
                        </p>
                        <button className="button secondary" onClick={handleRetry}>
                            Tekrar dene
                        </button>
                    </>
                )}
                {accounts.map((account) =>
                    account.configurationManaged ? (
                        <p key={account.username}>
                            <strong>{account.username}</strong> · ADMIN · Kurulum hesabı
                        </p>
                    ) : (
                        <UserRoleForm
                            key={`${account.username}:${account.role}`}
                            account={account}
                            onSave={handleSaveRole}
                        />
                    )
                )}
            </section>
        </div>
    )
}

function UsersPage() {
    const { user } = useAuth()
    if (user.role !== 'ADMIN') {
        return (
            <div className="workspace-content">
                <h1>Erişim reddedildi</h1>
                <p>Kullanıcı yönetimi için ADMIN rolü gerekir.</p>
                <Link to="/projects">Projelere dön</Link>
            </div>
        )
    }
    return <UserManagement />
}

export default UsersPage
