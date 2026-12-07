import { httpClient } from '../api/httpClient.js'

async function getAllUsers({ signal } = {}) {
    const response = await httpClient.get('/users', { signal })
    return response.data
}

async function saveUser(request) {
    const response = await httpClient.post('/users', request)
    return response.data
}

async function updateUserRole(username, role) {
    const response = await httpClient.put(`/users/${encodeURIComponent(username)}/role`, { role })
    return response.data
}

export const userService = { getAllUsers, saveUser, updateUserRole }
