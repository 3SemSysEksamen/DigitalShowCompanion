import {useState} from "react"

export default function Profile({title, defaultOpen = false}, children){

    return (
        <article className="profile">
            <h3>{title}</h3>
        </article>
    )
}